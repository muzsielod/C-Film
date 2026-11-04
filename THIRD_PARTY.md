# Third-party components

## OpenMemories: Framework Sony key identifiers

The values in `app/src/main/java/org/cfilm/camera/SonyKeys.java` correspond to the `ScalarInput`
key identifiers in [OpenMemories: Framework](https://github.com/ma1co/OpenMemories-Framework),
pinned for reference to commit `f8df3504d8684433a331ee869e64f67cc8be9730`. C-Film includes only
these numeric identifiers; it does not depend on or package the framework or stubs.

Copyright (c) 2016 ma1co

Permission is hereby granted, free of charge, to any person obtaining a copy of this software and
associated documentation files (the "Software"), to deal in the Software without restriction,
including without limitation the rights to use, copy, modify, merge, publish, distribute,
sublicense, and/or sell copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all copies or substantial
portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR IMPLIED, INCLUDING BUT
NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND
NONINFRINGEMENT. IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM,
DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT
OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

## Reference projects

[PMCADemo](https://github.com/ma1co/PMCADemo) is MIT-licensed and informed the Sony camera
compatibility research. No PMCADemo source files are copied into C-Film.

[Sony-PMCA-RE](https://github.com/ma1co/Sony-PMCA-RE) is an unofficial community installer and
reverse-engineering project. It is not a C-Film runtime dependency.

[M-Film](https://github.com/HNGSeries/M-Film) camera-side code and film definitions are
GPL-2.0-only. `FilmCatalog.java` adapts three definitions from
[`ml-dev/films/films.py`](https://github.com/HNGSeries/M-Film/blob/main/ml-dev/films/films.py):
Kodak Portra 400, Ilford HP5 Plus 400, and Kodak Tri-X 400. The definitions were translated to
Java `FilmLook` values and monochrome curves are expanded to three RGB channels. The app does not
include film LUTs or M-Film's Sony-incompatible Canon camera code. See the root `LICENSE`.
