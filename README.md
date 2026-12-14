# DIU Lost & Found Desk

A Java Swing desktop project for a campus desk to log found items, search records, and record when items are returned. The app starts with an empty inventory.

![Inventory and the found-item form with fictional records](docs/screenshots/inventory.png)

## Run in Eclipse

1. Configure JDK 17 or newer in Eclipse.
2. Open **File → Import → General → Existing Projects into Workspace** and select this folder.
3. Open **src → desk → Main.java**, then choose **Run As → Java Application**.

## Use the desk

1. Enter an item name, category, found location, and date, then select **Add to inventory**.
2. Search by ID, name, category, or location. Select **At desk** or **Returned** to narrow the results.
3. Verify the claim at the desk, select the matching row, and choose **Mark returned**. Confirm the return to preserve the row in the inventory with its updated status.

Records are saved in `data/inventory.properties` relative to the run configuration's working directory. Run one copy per inventory. The app uses the Java standard library and stores item records locally. The screenshot uses fictional examples.

## Source

- `Main` opens the Swing window and connects it to the inventory file.
- `DeskFrame` provides the entry form, search filters, and return confirmation.
- `Item` models a single found item and its return state.
- `ItemStore` validates records and saves inventory changes.
