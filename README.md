# My NES Emulator
## Why?
This project was inspired by the game [EmuDevz](https://store.steampowered.com/app/4260720/EmuDevz/),
which walks you through building an NES emulator in Javascript.  Go play it; it's well made,
and free to download.  I'll wait...

I had a lot of fun playing the game, but when I finished and tried to load the ROM for one
my favorite old games, Bomberman, it hung.  It turns out that EmuDevz took several
shortcuts for the sake of both efficiency and accessibility by less tech-oriented players.

One of the thrills of playing was getting deep into the guts of the old system and learning
all about how it was built.  I discovered that since the game system was extremely
popular, as well as underpowered, a lot of game designers used some pretty convoluted
programming tricks to squeeze performance out of it.  There was also some sloppy
programming here and there.  The result is that any emulator
that doesn't mimic the hardware exactly as built is subject to some unexpected bugs.

I refused to be deterred by Bomberman not working.  Rather than try to fix it within
the EmuDevz framework, I started over with my own Java-based design.  Again, I've been
having a blast, because I've had to overcome some of the obstacles that the EmuDevz
framework took care of for you.

It's a work in progress.

## Current state
First off, Bomberman works.  EmuDevz ran the CPU one instruction at a time, and advanced
the PPU between instructions.  As a result, the VBlank interrupt would only fire between
instructions, and the user-level code would never see it.  This version runs at the
machine cycle level, so if the VBlank occurs at the right time while an instruction
is running, the instruction gets to know about it first.

There's still a lot to be done.  The CPU and PPU are mostly finished, but until I get
the APU done, there's no sound.  The only controller that's implemented is keyboard-based,
which isn't the best way to play.  Mapper 0 is the only one that's implemented, so a
lot of games won't run at all.

And I'm sure there's way more left to do that I'm not thinking about off the top
of my head.