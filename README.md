# Clothes and Footwear Warehouse Search System

A Java console program for finding clothes and footwear in a warehouse.

## How to run

JDK 17+

```
./run.sh      # macOS / Linux
.\run.bat     # Windows
```

Tests: `./test.sh` or `.\test.bat`

## Features

- Sign up, sign in and profile
- Search by name, brand, color, gender, size, price or ID
- List of all products, sorted by name, brand, price or quantity
- Statistics for each category
- English and Uzbek

Choose a number in the menu and press Enter. `0` goes back or exits.

For typed commands instead of menus, run `./run.sh app-console.properties`.

## Architecture

`View -> Controller -> Service -> DAO -> CSV files`

Each layer uses the next one through an interface and gets it from a factory.

| Folder | Content |
|--------|---------|
| `src` | Program code |
| `test` | Unit tests (JUnit 5) |
| `data` | Products in CSV files |
| `app.properties` | Settings |
| `logs/app.log` | Error details, created when the program runs |
