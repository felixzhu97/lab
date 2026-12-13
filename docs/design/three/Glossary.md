# Glossary | Three

> 统一语言。列仅为 **名称 / Name**、**定义 / Definition**。  
> 名称：中文在前、英文在后。定义：中文在上、英文换行；定义含举例。

## Business Domains | 业务域总览

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 地理 / Geography | 地球表面位置、坐标与球面投影关系（如：WGS84 经纬度）。<br>The relationship between the position on the Earth's surface, coordinates, and spherical projection. (e.g. WGS84 lat/long). |
| 航线 / Route | 地球仪上连接起讫点的飞行路径（如：上海→伦敦飞线）。<br>Flight path connecting the departure and arrival points on the globe. (e.g. Shanghai→London flight arc). |
| 主题 / Theme | 地球仪场景的明暗与配色方案（如：亮色 / 暗色外观）。<br>Light and dark and color schemes for the globe scene. (e.g. light / dark appearance). |
| 地球仪 / Globe | 可交互旋转的三维地球可视化（如：可旋转 Three.js 地球仪）。<br>Interactive, rotatable 3D visualization of the Earth. (e.g. rotatable Three.js globe). |

## Domain Kernel | 领域内核

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 球面点 / SpherePoint | 单位球面上的三维笛卡尔坐标点（如：单位球面 (x,y,z)）。<br>Three-dimensional Cartesian coordinate points on the unit sphere. (e.g. unit sphere (x,y,z)). |
| 地理坐标 / GeoCoord | WGS 84 下的纬度与经度位置（如：39.9°N, 116.4°E）。<br>Latitude and longitude position under WGS 84. (e.g. 39.9°N, 116.4°E). |
| 单位球面投影 / Unit-sphere Projection | 把地理坐标映射到单位球面三维点的变换。<br>Transformation that maps a geographic coordinate onto a unit-sphere point. |
| 航线 / FlightRoute | 由起点与终点地理坐标定义的大圆航线（如：PVG → LHR）。<br>A great circle route defined by the geographical coordinates of the origin and destination. (e.g. PVG → LHR). |
| 默认航线 / Default Routes | 预置的一组示范城市对航线（如：六条示范大圆航线）。<br>A preset set of sample city-to-city routes. (e.g. six sample great-circle routes). |
| 航线目录 / RouteCatalog | 提供全部展示航线的查询端口。<br>Query port that supplies every displayed route. |
| 主题标识 / ThemeId | 亮色或暗色主题方案的标识（如：light；dark）。<br>Identifier of a light or dark theme. (e.g. light; dark). |
| 主题 / Theme | 主题聚合根：由主题标识、光照配置与调色板构成，维护配色一致性（如：亮色主题）。<br>Theme aggregate root composed of a theme id, lighting and palette, guarding palette consistency. (e.g. light theme). |
| 光照配置 / Lighting | 点光与半球光的颜色与强度。<br>Color and intensity of the point light and hemisphere light. |
| 颜色 / RgbColor | 各通道取 0 到 1 的不可变 RGB 颜色（如：0.3、0.8、1.0）。<br>An immutable RGB color with channels in the range 0 to 1. (e.g. 0.3, 0.8, 1.0). |
| 主题仓储 / ThemeRepository | 按标识重建主题聚合的仓储端口。<br>Repository port that reconstructs the Theme aggregate by id. |
| 大圆航线 / Great-circle Route | 球面上两点间的最短路径（如：北京→旧金山大圆）。<br>The shortest path between two points on a sphere. (e.g. Beijing→San Francisco great circle). |
| 场景图 / Scene Graph | 以层级节点组织三维物体与变换的结构。<br>Organize the structure of 3D objects and transformations using hierarchical nodes. |
| WebGL / WebGL | 浏览器中调用 GPU 绘制三维图形的接口。<br>Interface for calling the GPU to render 3D graphics in the browser. |

## Domain Model | 领域模型补遗

| 名称 / Name | 定义 / Definition |
| ----------- | ----------------- |
| 地图投影 / Map Projection | 将地球椭球面映射到平面的数学变换。<br>A mathematical transformation that maps the ellipsoid surface of the Earth onto a plane. |
| Phong 光照 / Phong Shading | 基于法线插值的局部光照着色模型。<br>Local illumination shading model based on normal interpolation. |
| glTF / glTF | 面向实时渲染的三维资产传输格式。<br>A 3D asset transmission format for real-time rendering. |
| WGS 84 / WGS 84 | 全球广泛使用的大地坐标参考系。<br>A geodetic coordinate reference system widely used around the world. |
| 陆地点阵 / Land Dots | 由陆地蒙版采样得到的球面点集合。<br>A set of spherical points sampled from the land mask. |
| 航线弧 / Flight Arc | 沿大圆航线绘制的三维弧线网格。<br>A 3D arc grid drawn along great circle routes. |
| 航线标记 / Route Marker | 航线端点的位置标记。<br>Location marker for the route endpoint. |
