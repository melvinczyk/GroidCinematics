"""Handcrafted memory arenas (docs/delve/ARENA_DESIGNS.md). python tools/memory_hall/handcrafted.py [name ...]"""
import sys, os
sys.path.insert(0, os.path.dirname(__file__))
import arenas_a, arenas_b, arenas_c
ALL = {}
for m in (arenas_a, arenas_b, arenas_c):
    for n in dir(m):
        f = getattr(m, n)
        if callable(f) and getattr(f, '__module__', '') == m.__name__: ALL[n] = f
if __name__ == '__main__':
    for n, f in ALL.items():
        if len(sys.argv) < 2 or n in sys.argv[1:]: f()
