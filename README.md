# Hand Gesture Control

Control scrolling, zoom and browser back/forward with hand gestures from your webcam.
Python (MediaPipe) tracks the hand; Java recognizes the gesture and performs the action.

## Gestures
End every gesture by closing your fist.

| Gesture | Action |
|---|---|
| Palm moves up | Scroll down |
| Palm moves down | Scroll up |
| Thumb and index move apart | Zoom in |
| Thumb and index move together | Zoom out |
| Swipe right | Back |
| Swipe left | Forward |

## Setup
1. Python 3.12 and JDK 17+
2. `python -m venv .venv` and activate it
3. `pip install -r requirements.txt`

## Run
1. Start the Java program (`java/Main.java`) first
2. `python python/hand_sender.py`
3. Click on your browser window (needed for the back/forward keys), and hover the mouse over the page

Press Esc in the camera window to quit.