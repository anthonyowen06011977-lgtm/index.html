"""Exercise the app's actual SQL with host SQLite and the bundled dataset."""
from pathlib import Path
import re
import sqlite3
import time

src = Path('app/src/main/java/org/cosmiccuriosity/app/Library.java').read_text()
def statement(prefix):
    return re.search('"(' + prefix + '[^"]+)"', src)[1]

db = sqlite3.connect(':memory:')
db.execute(statement('CREATE TABLE'))
for record in Path('app/src/main/assets/cards.tsv').read_text().splitlines():
    fields = record.split('\t')
    db.execute(statement('INSERT INTO'), fields + [fields[-1].split('. ')[0], 0])

def find(term, saved='0'):
    return [r[0] for r in db.execute(statement('SELECT id FROM cards WHERE saved'), (saved,term))]

for term in ["' OR 1=1 --", '%', '_', 'x' * 8192]:
    assert not find(term)
assert find('MOONLIGHT') == ['light']
assert not find('', '1')
db.execute(statement('UPDATE cards'), ('learning',))
assert find('', '1') == ['learning']
assert db.execute(statement('SELECT id FROM cards WHERE topic'), ('learning',)*2).fetchone()==('recall',)
start = time.monotonic()
for i in range(1000):
    assert len(find('')) == 6
elapsed = time.monotonic() - start
print(f'PASS bound queries, bookmark, topic and 1000 six-card searches in {elapsed:.4f}s on host SQLite {sqlite3.sqlite_version}')
assert elapsed < 5
