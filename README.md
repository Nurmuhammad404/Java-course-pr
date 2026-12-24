# Clothes and Footwear Warehouse Search System

A Java console program for finding products in a clothes and footwear warehouse.

Developer: Nurmuhammad, sobirovnurmuhammad4@gmail.com

## How to run

JDK 17+

```
./run.sh      # macOS / Linux
.\run.bat     # Windows
```

| | macOS / Linux | Windows |
|---|---|---|
| Unit tests | `./test.sh` | `.\test.bat` |
| Alternative configuration (typed commands) | `./run.sh app-console.properties` | `.\run.bat app-console.properties` |
| Logs | `cat logs/app.log` | `type logs\app.log` |

## Features

- Shows the name, version, creation date, developer and menu at the start
- Reads the products from text files
- Searches by one or several parameters: ID, name, brand, category, color, gender, size, price
- Shows ID, name, category, price, quantity and total value of every product found
- Lists all products sorted by name, brand, price or quantity
- Shows a clear message for wrong input, a missing file or no results, and keeps running
- Sign up, sign in, profile, contact page, statistics, English and Uzbek

## Menu

```
Sign in / Sign up
└── Main menu
    ├── Profile
    ├── Menu (products)
    │   ├── Clothes, Footwear, All products
    │   │   └── Show all, Search, Find by ID
    │   └── Statistics
    ├── Contact
    ├── Language
    └── Sign out
```

Type a number and press Enter. `0` goes back or exits. In Search, press Enter to skip a question.

## Typed commands

With the alternative configuration, the same program works with commands:

```
find brand=Nike price=50-150
find name="slim fit"
list sort=price order=desc
stats
help
exit
```

`help` shows all commands and parameters.

## Data

`data/clothing.csv` and `data/footwear.csv`:

```
id;name;brand;color;gender;material;price;quantity;type;size
F001;Air Max 90;Nike;White;Men;Leather;129.99;8;Sneakers;42
```

A damaged line is skipped and written to the log.

## Architecture

```
View -> Controller -> Service -> DAO -> CSV files
```

| Package | Responsibility |
|---------|----------------|
| `entity` | Abstract `Product` with `Clothing` and `Footwear`; `User` |
| `criteria` | Search conditions and sorting |
| `dao` | Reads and writes the files |
| `service` | Business logic: search, sorting, statistics, users |
| `controller` | Runs the commands and prepares the answers |
| `view` | Talks to the user: `MenuView` or `ConsoleView` |
| `config` | Reads the settings and creates all layers |
| `i18n`, `util` | English and Uzbek texts; shared helper for the factories |

**Low coupling:** each layer uses the next one through an interface and gets it from a factory. The two
views show this: they use the same controller, and only the settings file decides which one starts.

**Patterns:** Command, Factory, DAO, MVC.

## Tests

353 JUnit 5 test cases cover all layers. They use their own test data, not the files in `data`.

The progress report is in [report.md](report.md).
