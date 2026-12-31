# Nullspace Unexplored

## Entering Nullspace

Opening a framed door by hand outside Nullspace has a 1% chance of creating
a shared portal. The frame needs six full blocks, two on each side, one above
and one below. The corners are optional.

Anyone can see and enter the portal from the side where it was opened. Walking
through from the other side works like an ordinary door. The portal lasts while
at least one player can see part of it, even at the edge of the screen. It
disappears when everyone looks away or loses sight of it. Closing the door or
breaking either half or any frame block removes the portal for everyone.

With cheats enabled or game master permissions, run `/nullspace nextdoor` to
guarantee your next framed opening. Unframed doors, closing a door, triggering
redstone, or trying to open an iron door by hand won't use the guarantee. It
applies only to your next eligible opening and clears on disconnect.

Each opening picks a random copy of the original 11×14 entrance room on the
middle floor of the Backrooms level. The trip is one-way. Everyone sees the
same destination for that opening.
If the Nullspace world border moves past it, the server selects a new location
on that same floor and updates all viewers. If no suitable spot is found, the
doorway closes. The server checks the full room, collisions and border again
before teleporting. Edited entrances are skipped and never rebuilt over players' work.

The shader draws at screen resolution with camera bobbing, Minecraft's lightmap
and ambient occlusion. The preview uses loaded blocks where available and the
same entrance template as the generator elsewhere. The server starts loading
the four chunks containing the room on opening and renews their 30-second
loading tickets while the doorway is active.

In first person, the view continues through the threshold while Minecraft loads
the entrance, then fades into the actual room. Movement and facing rotate with
the doorway. Third person uses Minecraft's loading screen, as do first-person
loads that take longer than two seconds.

## Generating Nullspace

Use a fresh world for the new generator. Existing chunks from the flat dimension
are not converted. The dimension ID remains `nullspaceunexplored:backrooms`.

Edit `src/main/resources/data/nullspaceunexplored/dimension/backrooms.json`
to change the level list. Each layout has its own Java file under
`src/main/java/net/tetraeder4/nullspaceunexplored/worldgen/levels`.

| Layout | Center Y | Floor offsets | Generator |
| --- | ---: | --- | --- |
| purple (disabled) | 32 | −17, −5, +7 | `PurpleLevel.java` makes tight rooms and alcoves |
| blue | 96 | −19, −9, +1, +11 | `BlueLevel.java` makes square rooms |
| backrooms | 160 | −13, 0, +13 | `BackroomsLevel.java` makes irregular rooms and partitions |
| orange | 224 | −18, −6, +6 | `OrangeLevel.java` makes long halls |
| red (disabled) | 288 | −14, 0, +14 | `RedLevel.java` makes open halls with pillars |

* Set `"enabled": false` to skip a level while keeping its settings. Remove
  the flag or set it to `true` to restore the level in newly generated chunks.
* List levels and their `floors` from bottom to top. Each floor offset is
  relative to `center` and refers to the ground block. Set `relief` from 0 to 2
  for the maximum variation above or below that height in each sector.
  `ceiling` sets the maximum room height (3–8). Each floor in a sector uses
  the median requested height across open blocks. About a third of ordinary
  floors add a straight step or an eight-block-wide band aligned with the lights.
  Main stair halls and atriums keep the maximum height.
  Leave at least `ceiling + 2 + 2 * relief` between neighboring floor offsets.
* Keep all floors and ceilings within 24 blocks of the level center. Leave at
  least seven blocks of reinforced brick between levels, including relief.
  When extending the dimension, match the generator's `height` to `height` and
  `logical_height` in `dimension_type/backrooms.json`. Use multiples of 16
  and keep `min_y` at zero.
* Keep exactly one `backrooms` layout with offset 0 and no `block` override.
  Portals always use that floor, even if other levels are added or removed.
  For placeholder levels, set `block` to the desired solid block.
* To create a layout, copy a level class and register its method in
  `LevelLayout.java`. In `generate`, use the supplied seeded random source,
  sector origin and floor offset. `plan.rooms` visits connected room centers.
  `plan.room` carves rectangles and `plan.pillar` and `plan.partitions` preserve
  the routes between rooms.

Each 32×32 sector shares gates with its neighbors. Only gates between sectors
at different elevations have steps. Only ceiling panels exposed along height
changes and shaft edges get wallpaper covers. Breaking an interior panel
reveals the space between the surrounding supports.

Each 96×96 district reserves one sector for the entrance room. Between each
pair of floors within a level there are three compact switchback stairways
and one atrium staircase. Between major levels, each 192×192 area has one
stairway and three pits with shallow pools, one connection per district.

## Setup

For setup instructions, please see the [Fabric Documentation page](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up) related to the IDE that you are using.

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.
