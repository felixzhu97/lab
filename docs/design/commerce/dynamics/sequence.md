# Commerce Sequence Diagrams

RFC-style ASCII sequence diagrams covering core and most complex flows.

## Catalog Browse

```text
  Customer                Storefront              Catalog API             DB
  |                       |                       |                       |
  |      1. browse        |                       |                       |
  |---------------------->|                       |                       |
  |                       |   2. list products    |                       |
  |                       |---------------------->|                       |
  |                       |                       |       3. query        |
  |                       |                       |---------------------->|
  |                       |                       |       4. rows         |
  |                       |                       |<----------------------|
  |                       |     5. products       |                       |
  |                       |<----------------------|                       |
  |      6. render        |                       |                       |
  |<----------------------|                       |                       |
  |                       |                       |                       |
```

## Checkout + Payment

```text
  Customer                Storefront              Commerce API            Stripe                  DB
  |                       |                       |                       |                       |
  |    1. add to cart     |                       |                       |                       |
  |---------------------->|                       |                       |                       |
  |                       |  2. POST /checkout    |                       |                       |
  |                       |---------------------->|                       |                       |
  |                       |                       |               3. create order                 |
  |                       |                       |-----------------------+---------------------->|
  |                       |                       |  4. payment intent    |                       |
  |                       |                       |---------------------->|                       |
  |                       |                       |   5. client_secret    |                       |
  |                       |                       |<----------------------|                       |
  |                       |      6. intent        |                       |                       |
  |                       |<----------------------|                       |                       |
  |                       |                  7. confirm                   |                       |
  |                       |-----------------------+---------------------->|                       |
  |                       |                 8. succeeded                  |                       |
  |                       |<----------------------+-----------------------|                       |
  |                       |   9. confirm order    |                       |                       |
  |                       |---------------------->|                       |                       |
  |                       |                       |                10. mark paid                  |
  |                       |                       |-----------------------+---------------------->|
  |                       |     11. receipt       |                       |                       |
  |                       |<----------------------|                       |                       |
  |       12. done        |                       |                       |                       |
  |<----------------------|                       |                       |                       |
  |                       |                       |                       |                       |
```

## Stock Reservation & Order Consistency

```text
  Storefront              Order service           Inventory               DB
  |                       |                       |                       |
  |    1. place order     |                       |                       |
  |---------------------->|                       |                       |
  |                       |   2. reserve stock    |                       |
  |                       |---------------------->|                       |
  |                       |                       |     3. decrement      |
  |                       |                       |---------------------->|
  |                       |                       |        4. ok          |
  |                       |                       |<----------------------|
  |                       |     5. reserved       |                       |
  |                       |<----------------------|                       |
  |     6. confirmed      |                       |                       |
  |<----------------------|                       |                       |
  |                       | 7. release (timeout)  |                       |
  |                       |---------------------->|                       |
  |                       |                       |      8. restore       |
  |                       |                       |---------------------->|
  |                       |                       |        9. ok          |
  |                       |                       |<----------------------|
  |                       |                       |                       |
```

## Crawler Product Sync

```text
  Crawler                 Data-mining             Catalog API             DB
  |                       |                       |                       |
  |    1. raw product     |                       |                       |
  |---------------------->|                       |                       |
  |                       |     2. normalize      |                       |
  |                       |---------------------->|                       |
  |                       |                       |      3. upsert        |
  |                       |                       |---------------------->|
  |                       |                       |        4. ok          |
  |                       |                       |<----------------------|
  |                       |      5. synced        |                       |
  |                       |<----------------------|                       |
  |       6. delta        |                       |                       |
  |<----------------------|                       |                       |
  |                       |                       |                       |
```

## Admin Product Management

```text
  Operator                Admin UI                Admin API               DB
  |                       |                       |                       |
  |   1. edit product     |                       |                       |
  |---------------------->|                       |                       |
  |                       |     2. validate       |                       |
  |                       |---------------------->|                       |
  |                       |                       |      3. upsert        |
  |                       |                       |---------------------->|
  |                       |                       |        4. ok          |
  |                       |                       |<----------------------|
  |                       |       5. saved        |                       |
  |                       |<----------------------|                       |
  |     6. published      |                       |                       |
  |<----------------------|                       |                       |
  |                       |                       |                       |
```
