# Three Sequence Diagrams

RFC-style ASCII sequence diagrams covering core and most complex flows.

## Globe Bootstrap

```text
  Browser                 Globe host              Renderer                Assets
  |                       |                       |                       |
  |       1. mount        |                       |                       |
  |---------------------->|                       |                       |
  |                       |    2. scene spec      |                       |
  |                       |---------------------->|                       |
  |                       |                       |   3. load textures    |
  |                       |                       |---------------------->|
  |                       |                       |     4. textures       |
  |                       |                       |<----------------------|
  |                       |      5. session       |                       |
  |                       |<----------------------|                       |
  |    6. render loop     |                       |                       |
  |<----------------------|                       |                       |
  |                       |                       |                       |
```

## Theme & Route Loading

```text
  Browser                 Globe host              Theme catalog           Route catalog           Renderer
  |                       |                       |                       |                       |
  |   1. choose theme     |                       |                       |                       |
  |---------------------->|                       |                       |                       |
  |                       |    2. appearance      |                       |                       |
  |                       |---------------------->|                       |                       |
  |                       |      3. palette       |                       |                       |
  |                       |<----------------------|                       |                       |
  |                       |                  4. routes                    |                       |
  |                       |-----------------------+---------------------->|                       |
  |                       |                  5. routes                    |                       |
  |                       |<----------------------+-----------------------|                       |
  |                       |                       |   6. spec + colors    |                       |
  |                       |-----------------------+-----------------------+---------------------->|
  |                       |                       |  7. arcs + markers    |                       |
  |                       |<----------------------+-----------------------+-----------------------|
  |       8. globe        |                       |                       |                       |
  |<----------------------|                       |                       |                       |
  |                       |                       |                       |                       |
```

## Hover & Grab Interaction

```text
  Browser                 Globe host              Renderer
  |                       |                       |
  |       1. hover        |                       |
  |---------------------->|                       |
  |                       |      2. raycast       |
  |                       |---------------------->|
  |                       |        3. hit         |
  |                       |<----------------------|
  |      4. cursor        |                       |
  |<----------------------|                       |
  |       5. grab         |                       |
  |---------------------->|                       |
  |                       |      6. extrude       |
  |                       |---------------------->|
  |                       |       7. done         |
  |                       |<----------------------|
  |      8. release       |                       |
  |<----------------------|                       |
  |                       |                       |
```
