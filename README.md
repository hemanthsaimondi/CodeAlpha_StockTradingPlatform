# CodeAlpha_StockTradingPlatform

Console-based stock trading simulator in Java (CodeAlpha Java Programming Internship, Task 2).

## Features
- Market data display for several stocks with daily price changes
- Buy and sell operations with validation (funds, shares owned)
- Portfolio view with average cost, current value, profit/loss and overall return
- Portfolio performance tracked over time (day-by-day value chart)
- Transaction history
- File I/O: portfolio, prices and history are saved to `portfolio_data.txt` and reloaded on start

## OOP Design
| Class | Responsibility |
|-------|----------------|
| `Stock` | Symbol, name, price and simulated price movement |
| `Market` | Holds all stocks and advances the market one day |
| `Transaction` | One buy or sell record |
| `Portfolio` | Cash, holdings, transactions and value history |
| `DataStore` | Saves and loads data to a text file |
| `StockTradingPlatform` | Console menu and program entry point |

## Run
```
javac *.java
java StockTradingPlatform
```
Requires Java 14+. Start with 10,000 cash. Use option 7 to advance the market day, then check option 6 for performance.
