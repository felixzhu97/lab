# Lowcode Sequence Diagrams

RFC-style ASCII sequence diagrams covering core and most complex flows.

## Publish Page

```text
  Developer               SPA                     Templates               Vercel
  |                       |                       |                       |
  |       1. edit         |                       |                       |
  |---------------------->|                       |                       |
  |                       |    2. resolve lib     |                       |
  |                       |---------------------->|                       |
  |                       |      3. schema        |                       |
  |                       |<----------------------|                       |
  |      4. publish       |                       |                       |
  |---------------------->|                       |                       |
  |                       |              5. build + deploy                |
  |                       |-----------------------+---------------------->|
  |                       |                    6. url                     |
  |                       |<----------------------+-----------------------|
  |       7. share        |                       |                       |
  |<----------------------|                       |                       |
  |                       |                       |                       |
```

## Template Instantiate

```text
  Developer               SPA                     Template store          Project API
  |                       |                       |                       |
  |   1. pick template    |                       |                       |
  |---------------------->|                       |                       |
  |                       |       2. fetch        |                       |
  |                       |---------------------->|                       |
  |                       |      3. schema        |                       |
  |                       |<----------------------|                       |
  |                       |                4. instantiate                 |
  |                       |-----------------------+---------------------->|
  |                       |                  5. project                   |
  |                       |<----------------------+-----------------------|
  |       6. open         |                       |                       |
  |<----------------------|                       |                       |
  |                       |                       |                       |
```

## Component Drag-Drop

```text
  Developer               Canvas                  Component lib           Schema
  |                       |                       |                       |
  |       1. drag         |                       |                       |
  |---------------------->|                       |                       |
  |                       |      2. resolve       |                       |
  |                       |---------------------->|                       |
  |                       |       3. props        |                       |
  |                       |<----------------------|                       |
  |                       |               4. update schema                |
  |                       |-----------------------+---------------------->|
  |                       |                  5. schema                    |
  |                       |<----------------------+-----------------------|
  |     6. live view      |                       |                       |
  |<----------------------|                       |                       |
  |                       |                       |                       |
```

## Form Schema Rendering

```text
  Developer               Canvas                  Schema store            Renderer
  |                       |                       |                       |
  |    1. drop field      |                       |                       |
  |---------------------->|                       |                       |
  |                       |   2. update schema    |                       |
  |                       |---------------------->|                       |
  |                       |      3. schema        |                       |
  |                       |<----------------------|                       |
  |                       |                  4. render                    |
  |                       |-----------------------+---------------------->|
  |                       |                  5. preview                   |
  |                       |<----------------------+-----------------------|
  |     6. live view      |                       |                       |
  |<----------------------|                       |                       |
  |                       |                       |                       |
```
