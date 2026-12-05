# Advent of Code 2025

Use Python 3.13 or newer and Poetry. Run these commands from `y2025/`:

```sh
poetry install
poetry run python -m d1.main
poetry run python -m unittest d1.test
poetry run mypy d1/main.py
```

Replace `d1` with the day you want. Each `dN/` directory contains its solution, tests, and fixtures. Shared Python helpers live in `tools/`.

Day 10 builds a native extension when its tests are imported, so it also needs a C compiler and Python development headers.
