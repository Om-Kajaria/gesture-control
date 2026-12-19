import cv2, mediapipe as mp, socket, math

FIST_FRAMES_NEEDED = 5    # fist must be held this many frames
MIN_GESTURE_FRAMES = 8    # ignore very short recordings

hands = mp.solutions.hands.Hands(max_num_hands=1, min_detection_confidence=0.7)
cap = cv2.VideoCapture(0)
sock = socket.create_connection(("localhost", 5000))

def dist(a, b):
    return math.hypot(a.x - b.x, a.y - b.y)

def is_fist(lm):
    wrist = lm[0]
    for tip, pip in [(8, 6), (12, 10), (16, 14), (20, 18)]:
        if dist(lm[tip], wrist) > dist(lm[pip], wrist):
            return False          # this finger is straight
    return True

def to_line(lm):
    return ",".join(f"{p.x:.4f},{p.y:.4f},{p.z:.4f}" for p in lm)

recording = []
fist_count = 0
waiting_for_release = False       # after sending, wait for the fist to open

while True:
    ok, frame = cap.read()
    if not ok:
        break
    frame = cv2.flip(frame, 1)
    result = hands.process(cv2.cvtColor(frame, cv2.COLOR_BGR2RGB))

    if result.multi_hand_landmarks:
        lm = result.multi_hand_landmarks[0].landmark
        fist = is_fist(lm)

        if waiting_for_release:
            if not fist:
                waiting_for_release = False
        elif fist:
            fist_count += 1
            if fist_count >= FIST_FRAMES_NEEDED:
                if len(recording) >= MIN_GESTURE_FRAMES:
                    for line in recording:
                        sock.sendall((line + "\n").encode())
                    sock.sendall(b"END\n")
                recording = []
                fist_count = 0
                waiting_for_release = True
        else:
            fist_count = 0
            recording.append(to_line(lm))
    else:
        recording = []            # hand left the view: throw away
        fist_count = 0

    status = "FIST: wait" if waiting_for_release else f"Recording: {len(recording)}"
    cv2.putText(frame, status, (10, 30), cv2.FONT_HERSHEY_SIMPLEX, 1, (0, 255, 0), 2)
    cv2.imshow("camera", frame)
    if cv2.waitKey(1) & 0xFF == 27: #wait key waits for 1 milisec then it keeps the last 8 bits of the code whic is equal to 27 if Esc key has been pressed
        break

cap.release()
cv2.destroyAllWindows()