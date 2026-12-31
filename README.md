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

The doorway shader draws at screen resolution using the camera's view bobbing.
It shows a snapshot of the entrance and its block light taken when the door
opens. Before the room exists, the preview calculates lighting from the planned
panels. It uses Minecraft's lightmap and ambient occlusion setting. Changes to
the room appear on the next opening. The client preloads the textures on join, and
the server keeps the entrance chunk loaded without ticking it while players are
online. The preload ticket expires within 30 seconds of server ticks after the
last player leaves.

In first person, the view continues through the threshold while Minecraft loads
the entrance, then fades into the actual room. Movement and facing rotate with
the doorway. Third person uses Minecraft's loading screen, as do first-person
loads that take longer than two seconds.

The first crossing builds a lit room around (8, 1, 3) in
`nullspaceunexplored:backrooms` if the area above the carpet is still empty.
The trip is one-way.

## Setup

For setup instructions, please see the [Fabric Documentation page](https://docs.fabricmc.net/develop/getting-started/creating-a-project#setting-up) related to the IDE that you are using.

## License

This template is available under the CC0 license. Feel free to learn from it and incorporate it in your own projects.
