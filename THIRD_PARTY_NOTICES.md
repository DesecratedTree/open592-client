# Third-party notices

## RuneLite

`src/plugin-api/src/main/java/net/runelite/**`, `src/runelite/src/main/java/net/runelite/**`
and the `com.GameClient` facade are ported from RuneLite and from
[DesecratedTree/void-client-runelite](https://github.com/DesecratedTree/void-client-runelite).

RuneLite is Copyright (c) 2016-2017, Adam <Adam@sigterm.info>, All rights
reserved, and is distributed under the BSD 2-Clause License. Each ported file
keeps its original copyright header.

void-client is Copyright (c) 2021, Greg Hibberd, All rights reserved, and is
distributed under the BSD 3-Clause License; the full text is in
`src/plugin-api/LICENSE`.

Both licences require this notice to be retained in source and binary
distributions.

## 117 HD (RLHD)

`117HD_PLAN.md` follows [117HD/RLHD](https://github.com/117HD/RLHD) at commit
`7084736a64b3c768eb6e7a3de838623fce6366f6`. RLHD is Copyright (c) 2021, 117,
All rights reserved, and distributed under the BSD 2-Clause License. Its
repository notes that third-party assets are not covered by that license and
refers to its own [asset notice](https://github.com/117HD/RLHD/blob/7084736a64b3c768eb6e7a3de838623fce6366f6/src/main/resources/rs117/hd/scene/textures/000_licenses.txt).
The 592 code and shaders are local implementations. The eight files below
are unmodified [CC0](https://creativecommons.org/publicdomain/zero/1.0/) images
from that revision in the RuneLite plugin's hd/textures directory.

| Colour and normal | Source recorded by RLHD |
| --- | --- |
| gravel.jpg, gravel_n.png | [Rocks022](https://ambientcg.com/view?id=Rocks022), credited to 3dtextures |
| rock_3.jpg, rock_3_n.png | [ambientCG Rock032](https://ambientcg.com/view?id=Rock032) |
| rock_4.jpg, rock_4_n.png | [ambientCG Rock028](https://ambientcg.com/view?id=Rock028) |
| hd_concrete.jpg, hd_concrete_n.png | [ambientCG Rock030](https://ambientcg.com/view?id=Rock030) |

## Other libraries

| Library | Licence |
| --- | --- |
| Guice, Guava, Gson | Apache License 2.0 |
| SLF4J, Logback | MIT / EPL 1.0 (dual) |
| JOpt Simple | MIT |
| Apache Commons Text | Apache License 2.0 |
| Radiance, Substance | BSD 3-Clause |
| Lombok (build only) | MIT |
