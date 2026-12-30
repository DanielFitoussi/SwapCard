# 0009 · Room keeps a picture's address, Coil keeps the picture

## Context
Pictures must show with no network (C11.1, T5.3). The project brief (llms.txt), point 5, asks for a cache of objects and images, and allows Coil for images.

## Decision
Room stores the URL of a picture. The picture itself is in Coil's disk cache (lecture 8, slide 51).

## Price
- Coil may drop an old picture while its listing is still saved, so it can show offline without its picture.

## So do not
- No picture bytes in Room.
- No Coil for anything but images.
