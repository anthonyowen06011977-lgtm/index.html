"""Run only on a fresh disposable CI emulator."""
import re
import subprocess
import xml.etree.ElementTree as ET

def adb(*args):
    return subprocess.check_output(['adb', *args], text=True, timeout=40).strip()

def node(label):
    adb('shell','uiautomator','dump','/sdcard/view.xml')
    root = ET.fromstring(adb('exec-out','cat','/sdcard/view.xml'))
    for item in root.iter('node'):
        if item.get('text') == label or item.get('class') == label:
            return item
    raise AssertionError((label,[i.get('text') for i in root.iter('node')]))

def tap(label):
    x,y,r,b = map(int,re.findall(r'\d+',node(label).get('bounds')))
    adb('shell','input','tap',str((x+r)//2),str((y+b)//2))

package = 'org.cosmiccuriosity.app'
adb('shell','cmd','connectivity','airplane-mode','enable')
assert adb('shell','settings','get','global','airplane_mode_on')=='1'
print('Offline API',adb('shell','getprop','ro.build.version.sdk'))
def start():
    result = adb('shell','am','start','-W','-n',package+'/.MainActivity')
    print(result)
    assert int(re.search(r'TotalTime: (\d+)',result)[1]) < 10000

start()
node('Observation')
tap('Next idea')
node('Learning')
tap('Bookmark')
tap('Short summaries')
adb('shell','am','force-stop',package)
start()
node('Learning')
node('Remove bookmark')
assert node('Short summaries').get('checked') == 'true'
tap('Related idea')
node('Recall')
tap('Bookmarks only')
node('Learning')
tap('Remove bookmark')
node('No ideas found')
tap('Bookmarks only')
tap('android.widget.EditText')
adb('shell','input','text','moonlight')
adb('shell','input','keyevent','KEYCODE_BACK')
tap('Search')
node('Light travel')
print('PASS offline navigation, persistence, related, favorites, empty state, search')
