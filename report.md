# Progress report — Clothes and Footwear Warehouse Search System

Developer: Nurmuhammad

## Progress table

| # | Stage | Start date | End date | Comment |
|---|-------|-----------|----------|---------|
| 1 | Task clarification, repository, work plan | 2026-12-22 | 2026-12-22 | Local Git repo created, no build tool (plain IntelliJ project), JUnit 5 jars in `lib/` |
| 2 | Analysis (MVP / additional / advanced functionality) | 2026-12-22 | 2026-12-22 | See "Analysis" below |
| 3 | Use cases | 2026-12-22 | 2026-12-22 | See "Use cases" below |
| 4 | Search for solutions (architecture) | 2026-12-22 | 2026-12-22 | Layered architecture: View -> Controller -> Service -> DAO |
| 5 | Software development | 2026-12-22 | 2026-12-22 | Entities, DAO, service, controller, view, startup layer and 225 unit tests, each layer in its own commit |
| 6 | Development completion | 2026-12-22 | 2026-12-22 | Use cases checked, see "Final check" below |
| 7 | Presentation | | | To do: demo to the instructor |

## Analysis

**Subject area.** A warehouse that stores clothes and footwear. Every product has an ID, name,
brand, colour, gender, material, price and quantity in stock. Clothes also have a type and a size
(XS..XXL); footwear has a type and a shoe size (EU).

**Basic functionality (MVP)**
- Show the application banner (name, version, creation date, developer) and the list of commands.
- Read the inventory from CSV text files (`data/clothing.csv`, `data/footwear.csv`).
- Search products by one or several parameters (id, name, brand, category, ...).
- Show a list of matching products with price, quantity and total value, or "no products found".
- Show all products sorted by a chosen field.
- Handle errors (wrong command, wrong value, missing file) with clear messages.
- Exit command.

**Additional functionality**
- Range search for price and quantity (`price=20-80`, `quantity=-5` for low stock).
- Descending / ascending sort order.
- `stats` command: number of products, units and stock value per category.
- Log file for developer-level error details.

**Advanced functionality (future)**
- Add / change / remove products and save them back to the files.
- Another data format (JSON) by replacing the `ProductSource` implementation.
- Batch mode that reads commands from a file.

## Use cases

| Use case | Action | Result |
|----------|--------|--------|
| Get familiar with the program | Start the program | Banner with name, version, date and developer; list of commands; program waits for a command |
| Search products | `find brand=Nike price=50-120` | Table of matching products with price, quantity and total value |
| Search with no result | `find brand=Unknown` | Message "No products found." |
| Show everything, sorted | `list sort=price order=desc` | All products sorted by price, most expensive first |
| Low stock check | `find quantity=-5` | Products with at most 5 items in stock |
| See totals | `stats` | Products, units and stock value per category |
| Wrong input | `find price=abc` | Error message, program keeps running |
| Exit | `exit` | Goodbye message, program stops |

## Architecture

`View -> Controller -> Service -> DAO -> CSV files`. Every layer talks only to the layer below it,
through an interface obtained from a factory. Details are in `README.md`.

## Final check

| Planned | Status | Comment |
|---------|--------|---------|
| Banner with name, version, date, developer, then the menu | Done | `ConsoleView.start()`, data from `app.properties` |
| Read inventory from CSV text files | Done | `data/clothing.csv`, `data/footwear.csv` |
| Search by several parameters | Done | 11 parameters, all combined with AND |
| Result list with details, or "No products found." | Done | table with price, quantity and total value |
| List everything in a chosen order | Done | `list sort=... order=...` |
| Errors handled with clear messages | Done | wrong command, wrong value, missing file, missing settings |
| Exit command | Done | `exit` (and end of input) |
| Additional: ranges, `stats`, log file | Done | |
| Advanced: add/change/remove products, JSON, batch mode | Not done | outside the scope of the first version |

Basic functionality: 100 %, additional: 100 %, advanced: 0 % (planned for the future).

### Demonstration scenario

1. Start the program: banner and menu.
2. `find brand=Nike price=50-150` - search with two parameters.
3. `find name="slim fit"` - quoted value.
4. `find brand=Nobody` - nothing found.
5. `list sort=price order=desc` - the whole list sorted.
6. `find quantity=-3 sort=quantity` - low stock.
7. `stats` - totals per category.
8. `find price=abc` and `foo` - errors, the program keeps running.
9. `exit`.
