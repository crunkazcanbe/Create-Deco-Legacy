import socket, sys, time
import os
port = int(os.environ.get('CCRAFT_PORT', '25610'))   # ClaudeCraft port of YOUR game: check ss -ltnp + /proc/PID/cwd first
def send(cmd):
    with socket.create_connection(('127.0.0.1', port), timeout=5) as s:
        s.sendall((cmd + '\n').encode()); s.settimeout(30); d = b''
        while b'\n' not in d:
            c = s.recv(4096)
            if not c: break
            d += c
        return d.decode('utf-8', 'replace').strip()
lines = [l for l in open(sys.argv[1]).read().splitlines() if l and not l.startswith('#')]
for i, l in enumerate(lines):
    r = send('cmd ' + l)
    if not r.startswith('OK'): print('ERR', i, l, r)
    time.sleep(float(sys.argv[2]) if len(sys.argv) > 2 else 0.05)
print('sent', len(lines))
