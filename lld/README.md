# LLD — Amazon SDE-1 prep

One folder per question: `index.html` (flow → interview code → DB tables → complete code with output) and the runnable `.java` file.

| # | Question | Pattern | Status | Notes | Code |
|---|---|---|---|---|---|
| 00 | **SOLID + Design Patterns (read first)** | 5 principles + 10 patterns | Done | [notes](https://utkarshsingh775.github.io/dsa/lld/00-solid-and-patterns/) · [source](00-solid-and-patterns/index.html) | [PatternsCheck.java](00-solid-and-patterns/PatternsCheck.java) |
| 01 | Parking Lot | Strategy | Done | [notes](https://utkarshsingh775.github.io/dsa/lld/01-parking-lot/) · [source](01-parking-lot/index.html) | [ParkingLotDemo.java](01-parking-lot/ParkingLotDemo.java) |
| 02 | File Search (Unix `find`) | Specification + Composite | Done | [notes](https://utkarshsingh775.github.io/dsa/lld/02-file-search/) · [source](02-file-search/index.html) | [FileSearchDemo.java](02-file-search/FileSearchDemo.java) |
| 03 | Amazon Locker | Strategy + OTP booking | Done | [notes](https://utkarshsingh775.github.io/dsa/lld/03-amazon-locker/) · [source](03-amazon-locker/index.html) | [AmazonLockerDemo.java](03-amazon-locker/AmazonLockerDemo.java) |
| 04 | LRU Cache | HashMap + DLL | Done | [notes](https://utkarshsingh775.github.io/dsa/lld/04-lru-cache/) · [source](04-lru-cache/index.html) | [LRUCacheDemo.java](04-lru-cache/LRUCacheDemo.java) |
| 05 | LFU Cache | 2 maps + freq lists | Done | [notes](https://utkarshsingh775.github.io/dsa/lld/05-lfu-cache/) · [source](05-lfu-cache/index.html) | [LFUCacheDemo.java](05-lfu-cache/LFUCacheDemo.java) |
| 06 | Elevator | Strategy + LOOK scheduling | Done | [notes](https://utkarshsingh775.github.io/dsa/lld/06-elevator/) · [source](06-elevator/index.html) | [ElevatorDemo.java](06-elevator/ElevatorDemo.java) |
| 07 | Vending Machine | State | Done | [notes](https://utkarshsingh775.github.io/dsa/lld/07-vending-machine/) · [source](07-vending-machine/index.html) | [VendingMachineDemo.java](07-vending-machine/VendingMachineDemo.java) |
| 08 | Rate Limiter | Strategy (token bucket / sliding window) | Done | [notes](https://utkarshsingh775.github.io/dsa/lld/08-rate-limiter/) · [source](08-rate-limiter/index.html) | [RateLimiterDemo.java](08-rate-limiter/RateLimiterDemo.java) |
| 09 | Snake and Ladder | Queue + jump map | Done | [notes](https://utkarshsingh775.github.io/dsa/lld/09-snake-ladder/) · [source](09-snake-ladder/index.html) | [SnakeLadderDemo.java](09-snake-ladder/SnakeLadderDemo.java) |
| 10 | BookMyShow | Two-phase booking + seat lock | Done | [notes](https://utkarshsingh775.github.io/dsa/lld/10-bookmyshow/) · [source](10-bookmyshow/index.html) | [BookMyShowDemo.java](10-bookmyshow/BookMyShowDemo.java) |

Run any question: `cd lld/01-parking-lot && javac *.java && java ParkingLotDemo`

"notes" links work once GitHub Pages is on (Settings → Pages → Deploy from branch `main`, folder `/`).
