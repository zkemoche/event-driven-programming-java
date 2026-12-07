# Bug Fix Documentation

## Bug 1: Blocking the EDT
- **Symptom:** UI freezes when button clicked (the window cannot be moved, resized, or interacted with for 5 seconds).
- **Cause:** Long operation (`Thread.sleep(5000)`) runs directly on the Event Dispatch Thread (EDT) inside the `ActionListener`.
- **Fix:** Run the long operation in a separate background thread, then schedule the UI label update back on the EDT using `SwingUtilities.invokeLater()`.
- **Code Change:** Wrapped `Thread.sleep(5000)` inside `new Thread(() -> { ... }).start()` and wrapped `statusLabel.setText("Done!");` inside `SwingUtilities.invokeLater(() -> statusLabel.setText("Done!"));`.

```java
processButton.addActionListener(e -> {
    new Thread(() -> {
        try {
            Thread.sleep(5000);
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> statusLabel.setText("Done!"));
    }).start();
});
```

## Bug 2: Missing Listener
- **Symptom:** Button click does nothing; the counter remains at `Count: 0`.
- **Cause:** No `ActionListener` was registered on `incrementButton`, so click events were ignored.
- **Fix:** Added an `ActionListener` to `incrementButton` that increments `count` and updates `countLabel`.
- **Code Change:** Registered `incrementButton.addActionListener(e -> { count++; countLabel.setText("Count: " + count); });` before adding the button to the frame.

```java
incrementButton.addActionListener(e -> {
    count++;
    countLabel.setText("Count: " + count);
});
```

## Bug 3: Wrong Thread
- **Symptom:** Erratic UI behavior, race conditions, and potential thread-safety crashes when updating the clock.
- **Cause:** The GUI component (`timeLabel.setText(...)`) was updated directly from a background `Thread` rather than the Event Dispatch Thread (EDT).
- **Fix:** Used `SwingUtilities.invokeLater()` inside the background loop to marshal GUI updates onto the EDT.
- **Code Change:** Replaced `timeLabel.setText("Time: " + new Date());` with `SwingUtilities.invokeLater(() -> timeLabel.setText("Time: " + new Date()));`.

```java
new Thread(() -> {
    while (running) {
        SwingUtilities.invokeLater(() -> timeLabel.setText("Time: " + new Date()));
        try {
            Thread.sleep(1000);
        } catch (InterruptedException ex) {
            ex.printStackTrace();
        }
    }
}).start();
```

## Bug 4: Memory Leak
- **Symptom:** Memory usage grows continuously over time even after buttons are removed from the screen.
- **Cause:** `buttonPanel.removeAll()` removed the buttons from the UI container, but strong references remained stored in the `createdButtons` `ArrayList`, preventing garbage collection.
- **Fix:** Cleared the `createdButtons` list whenever all buttons are removed from the UI.
- **Code Change:** Added `createdButtons.clear();` inside the `removeButton` `ActionListener`.

```java
removeButton.addActionListener(e -> {
    buttonPanel.removeAll();
    createdButtons.clear();
    buttonPanel.revalidate();
    buttonPanel.repaint();
});
```
