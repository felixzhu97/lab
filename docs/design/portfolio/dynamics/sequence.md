# Portfolio Sequence Diagrams

RFC-style ASCII sequence diagrams covering core and most complex flows.

## Auth Login

```text
  Client                  Auth API                DB
  |                       |                       |
  |       1. login        |                       |
  |---------------------->|                       |
  |                       |      2. verify        |
  |                       |---------------------->|
  |                       |        3. ok          |
  |                       |<----------------------|
  |       4. token        |                       |
  |<----------------------|                       |
  |        5. /me         |                       |
  |---------------------->|                       |
  |      6. profile       |                       |
  |<----------------------|                       |
  |                       |                       |
```

## Quote Subscription

```text
  Client                  API                     Feed (WS)               Market data
  |                       |                       |                       |
  |     1. subscribe      |                       |                       |
  |---------------------->|                       |                       |
  |                       |   2. join channel     |                       |
  |                       |---------------------->|                       |
  |                       |                       |      3. connect       |
  |                       |                       |---------------------->|
  |                       |                       |       4. ticks        |
  |                       |                       |<----------------------|
  |                5. push quote                  |                       |
  |<----------------------+-----------------------|                       |
  |     6. snapshot       |                       |                       |
  |<----------------------|                       |                       |
  |                       |                       |                       |
```

## Portfolio Aggregation

```text
  Client                  Java proxy              Python service          DB
  |                       |                       |                       |
  |  1. GET /portfolio    |                       |                       |
  |---------------------->|                       |                       |
  |                       |     2. aggregate      |                       |
  |                       |---------------------->|                       |
  |                       |                       |     3. positions      |
  |                       |                       |---------------------->|
  |                       |                       |       4. rows         |
  |                       |                       |<----------------------|
  |                       |     5. computed       |                       |
  |                       |<----------------------|                       |
  |     6. portfolio      |                       |                       |
  |<----------------------|                       |                       |
  |                       |                       |                       |
```

## Watchlist

```text
  Client                  API                     DB
  |                       |                       |
  |    1. add symbol      |                       |
  |---------------------->|                       |
  |                       |      2. insert        |
  |                       |---------------------->|
  |                       |        3. ok          |
  |                       |<----------------------|
  |       4. list         |                       |
  |---------------------->|                       |
  |                       |       5. query        |
  |                       |---------------------->|
  |                       |       6. rows         |
  |                       |<----------------------|
  |      7. render        |                       |
  |<----------------------|                       |
  |                       |                       |
```

## Trade Order & Settlement

```text
  Client                  Trade API               Order service           Settlement              DB
  |                       |                       |                       |                       |
  |    1. place order     |                       |                       |                       |
  |---------------------->|                       |                       |                       |
  |                       |     2. validate       |                       |                       |
  |                       |---------------------->|                       |                       |
  |                       |                       |      3. settle        |                       |
  |                       |                       |---------------------->|                       |
  |                       |                       |                       |      4. record        |
  |                       |                       |                       |---------------------->|
  |                       |                       |                       |        5. ok          |
  |                       |                       |                       |<----------------------|
  |                       |                       |      6. settled       |                       |
  |                       |                       |<----------------------|                       |
  |                       |       7. fill         |                       |                       |
  |                       |<----------------------|                       |                       |
  |   8. confirmation     |                       |                       |                       |
  |<----------------------|                       |                       |                       |
  |                       |                       |                       |                       |
```
