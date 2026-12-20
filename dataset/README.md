# Our dataset

This folder has 16 pairs of file versions and 446 line mappings (70 of them are `-1`). Every pair was
reviewed by a group member; see "Who reviewed the mappings" below.

Each pair has an old file `X_1`, a new file `X_2`, and an `X.xml` file with the expected mappings, in the
same format as the professor's dataset:

```xml
<TEST NAME="TEST3" FILE="OptionGroup.java">
  <VERSION NUMBER="1" CHECKED="TRUE"> ... the tracked lines, mapped to themselves ... </VERSION>
  <VERSION NUMBER="2" CHECKED="TRUE">
     <LOCATION ORIG="84" NEW="101" />   <!-- setSelected moved below setRequired -->
  </VERSION>
</TEST>
```

`ORIG` is the line number in `X_1` and `NEW` is where that line ended up in `X_2` (both start at 1).
`-1` means the line isn't in the new file anymore. We left a short comment next to every mapping saying
why we chose it.

| Pair | Where it's from | Lines (old/new) | Mappings | -1 | What changed |
|---|---|---|---|---|---|
| Calculator (Java) | we wrote it | 39 / 37 | 21 | 6 | renamed parameters, new comments, two methods swapped, two statements merged, a method deleted, a print line split in two |
| Library (Java) | we wrote it | 34 / 74 | 19 | 5 | new imports and fields, a field and its getter deleted, constructor changed, two assignments moved into a new method, edited lines |
| OptionGroup (Java) | Apache Commons CLI | 173 / 155 | 33 | 0 | methods reordered, opening braces moved onto the declaration line, two-line Javadoc comments joined into one, an edited condition |
| OptionValidator (Java) | Apache Commons CLI | 83 / 137 | 30 | 2 | lots of lines added near the top (later lines move down by up to 61), edited statements, a rewritten loop, deleted lines |
| compat (Python) | psf/requests | 81 / 63 | 34 | 13 | the Python 2 branch deleted, the Python 3 branch un-indented, a block moved up, some lines that appear twice (only one copy is kept), a reworded docstring |
| Classroom (Java) | we wrote it | 48 / 97 | 28 | 3 | fields made static, a method replaced by one that reads IDs like COMP-2057, if/else branches swapped, a new method with genre → class numbers and class → students HashMaps |
| RestaurantOrder (Java) | we wrote it | 63 / 71 | 34 | 6 | two ArrayLists replaced by HashMaps, a field and its setter deleted, a method moved up, a constant pulled out, a print line split in two |
| PunchClock (Java) | we wrote it | 58 / 83 | 32 | 2 | one worker became many (HashMap by employee number), shifts stored as comma-separated "start-end" text, overtime pay added, every method got a new parameter |
| ParkingGarage (Java) | we wrote it | 57 / 64 | 29 | 7 | a boolean array and a counter deleted, a method moved to the top, an if/else turned into a ternary, a daily maximum fee added |
| PetShelter (Java) | we wrote it | 46 / 61 | 26 | 5 | dog and cat lists merged into one HashMap, two admit methods merged into one, the adoption counter replaced by an adopter → pets HashMap |
| GymMembership (Java) | we wrote it | 46 / 72 | 24 | 0 | a counter became a visits-per-day HashMap, a boolean became a status string, an if/else-if chain became a switch, a method renamed |
| MovieTheater (Java) | we wrote it | 44 / 64 | 24 | 2 | a field deleted (price now computed), a nested loop replaced by Arrays.fill, seats booked by label ("A3") with a bookings HashMap |
| Inventory (Java) | we wrote it | 54 / 63 | 30 | 9 | parallel arrays replaced by HashMaps, a search method deleted, an else-if chain rewritten as early returns, restock added |
| Hotel (Java) | we wrote it | 41 / 53 | 26 | 5 | two arrays replaced by a room → guest HashMap, one rate became a rate per room type, a welcome line inserted |
| VendingMachine (Java) | we wrote it | 38 / 64 | 23 | 0 | parallel arrays replaced by HashMaps filled in a new constructor, number slots became codes ("A1"), coin checking added |
| GradeBook (Java) | we wrote it | 57 / 69 | 33 | 5 | arrays replaced by a student → grades HashMap, a method moved to the top and made static, averaging moved into a new method, a print line split in two |
| **Total** | | | **446** | **70** | |

## Where the real-world files come from

| Pair | Repository and file | Old version (`_1`) | New version (`_2`) |
|---|---|---|---|
| OptionGroup | https://github.com/apache/commons-cli, `src/main/java/org/apache/commons/cli/OptionGroup.java` | `2b026b24d9965586b3c13d4b48f191970de2c770` | `4e8b3a2584ddac7411e20cdaca75b160787d7fa9` (the "Clean ups." and "Sort members." commits) |
| OptionValidator | https://github.com/apache/commons-cli, `src/main/java/org/apache/commons/cli/OptionValidator.java` | `2bf6522bbfafb2cb08dd3903cdf53abcb7681147` | `19fb139a8b7ca101eceb442789d68f686e94c3d2` (CLI-322, adds '-' as an option character) |
| compat | https://github.com/psf/requests, `requests/compat.py` | `79f60274f7e461b8fd2f579e741f748438d7eadb` | `8bce583b9547c7b82d44c8e97f37cf9a16cbe758` ("Farewell, sweet Concorde!", which removed Python 2 support) |

Both projects use the Apache License 2.0, which allows copying their files. We copied them without
changing anything, and `THIRD-PARTY-LICENSE.txt` has a copy of the license and the notices both
projects ask to be kept with their files.

## Why we picked these

We wrote Calculator and Library ourselves so that every kind of change from the project description
shows up at least once. For the other three we wanted changes made by real developers: one commit that
reorders methods, one feature change that adds a lot of lines, and one big deletion where the remaining
code gets un-indented. `compat.py` also gives us a second language (Python), and it has duplicated lines,
which are hard to track.

The other 11 pairs (Classroom, RestaurantOrder, PunchClock, ParkingGarage, PetShelter, GymMembership,
MovieTheater, Inventory, Hotel, VendingMachine, GradeBook) are small programs we wrote, each followed by
a bigger refactoring: arrays and ArrayLists swapped for HashMaps, methods moved, merged or replaced,
fields and methods deleted, and if/else chains rewritten. They add many more edited, moved and deleted
lines than the first five pairs.

## How we decided the mappings

We decided each mapping by reading the two versions side by side (our line-tracking tool was not used
for this), and each pair was then reviewed by the group member listed below. The rules we followed:

1. If a line still does the same job, it maps to its new position, even if its text was edited.
2. If a line gets split into several lines, it maps to the first piece. The professor's dataset does the
   same thing.
3. If one statement that was spread over several lines gets joined into a single line, every piece maps
   to that line (like the DoubleCache test in the professor's dataset). If two separate statements get
   combined (Calculator lines 12 and 13), the one doing the calculation maps to the new line and the
   other one maps to `-1`.
4. If the statement is gone, the line maps to `-1`.
5. If we couldn't honestly tell where a line went (for example a `<p>` tag that ended up between two
   different paragraphs), we didn't track it.

## Who reviewed the mappings

| Pairs | Files | Reviewed by |
|---|---|---|
| Classroom, RestaurantOrder, PunchClock, ParkingGarage, PetShelter, GymMembership, MovieTheater, Inventory, Hotel, VendingMachine, GradeBook | `Classroom_1.java` / `Classroom_2.java` / `Classroom.xml`, `RestaurantOrder_1.java` / `RestaurantOrder_2.java` / `RestaurantOrder.xml`, `PunchClock_1.java` / `PunchClock_2.java` / `PunchClock.xml`, `ParkingGarage_1.java` / `ParkingGarage_2.java` / `ParkingGarage.xml`, `PetShelter_1.java` / `PetShelter_2.java` / `PetShelter.xml`, `GymMembership_1.java` / `GymMembership_2.java` / `GymMembership.xml`, `MovieTheater_1.java` / `MovieTheater_2.java` / `MovieTheater.xml`, `Inventory_1.java` / `Inventory_2.java` / `Inventory.xml`, `Hotel_1.java` / `Hotel_2.java` / `Hotel.xml`, `VendingMachine_1.java` / `VendingMachine_2.java` / `VendingMachine.xml`, `GradeBook_1.java` / `GradeBook_2.java` / `GradeBook.xml` | Demi Kilanko |
| Calculator, Library, OptionGroup, OptionValidator, compat | `Calculator_1.java` / `Calculator_2.java` / `Calculator.xml`, `Library_1.java` / `Library_2.java` / `Library.xml`, `OptionGroup_1.java` / `OptionGroup_2.java` / `OptionGroup.xml`, `OptionValidator_1.java` / `OptionValidator_2.java` / `OptionValidator.xml`, `compat_1.py` / `compat_2.py` / `compat.xml` | Rayan Chami |

Each reviewer compared every `ORIG` → `NEW` mapping in the pair's XML file against the `_1` (old) and
`_2` (new) files side by side, and confirmed that the new line is the same line of code (or that a `-1`
line no longer exists).
