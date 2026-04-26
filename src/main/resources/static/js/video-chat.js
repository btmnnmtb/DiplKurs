let localStream;
let peerConnection;
let stompClient;
let remoteUserId = null;
let pendingCandidates = [];
let isLeaving = false;

const localVideo = document.getElementById("localVideo");
const remoteVideo = document.getElementById("remoteVideo");
const toggleMicBtn = document.getElementById("toggleMicBtn");
const toggleCameraBtn = document.getElementById("toggleCameraBtn");
const hangupBtn = document.getElementById("hangupBtn");

const reportModal = document.getElementById("reportModal");
const saveReportBtn = document.getElementById("saveReportBtn");
const closeReportBtn = document.getElementById("closeReportBtn");
const cancelReportBtn = document.getElementById("cancelReportBtn");

const pcConfig = {
    iceServers: [
        { urls: "stun:stun.l.google.com:19302" }
    ]
};

async function initMedia() {
    localStream = await navigator.mediaDevices.getUserMedia({
        video: true,
        audio: true
    });

    localVideo.srcObject = localStream;
    console.log("VIDEO_WEB: local media started");
}

function connectSocket() {
    const socket = new SockJS("/ws-video-sockjs");
    stompClient = Stomp.over(socket);

    stompClient.connect({}, () => {
        console.log("VIDEO_WEB: connected, roomId =", roomId);

        stompClient.subscribe("/topic/video/" + roomId, async (message) => {
            const data = JSON.parse(message.body);
            console.log("VIDEO_WEB: signal received", data);

            if (data.senderId === currentUserId) return;

            switch (data.type) {
                case "join":
                    remoteUserId = data.senderId;

                    if (!peerConnection) {
                        await createPeerConnection();
                    }

                    if (currentUserId < remoteUserId) {
                        await createAndSendOffer();
                    }
                    break;

                case "offer":
                    remoteUserId = data.senderId;
                    await handleOffer(JSON.parse(data.payload));
                    break;

                case "answer":
                    await handleAnswer(JSON.parse(data.payload));
                    break;

                case "ice-candidate":
                    await handleCandidate(JSON.parse(data.payload));
                    break;

                case "leave":
                    closeConnection();
                    break;
            }
        });

        sendSignal("join", null);
    }, (error) => {
        console.error("VIDEO_WEB: stomp connect error", error);
    });
}

async function createPeerConnection() {
    peerConnection = new RTCPeerConnection(pcConfig);

    localStream.getTracks().forEach(track => {
        peerConnection.addTrack(track, localStream);
    });

    peerConnection.ontrack = async (event) => {
        console.log("VIDEO_WEB: remote track received", event);

        let stream = event.streams && event.streams[0];

        if (!stream) {
            stream = remoteVideo.srcObject instanceof MediaStream
                ? remoteVideo.srcObject
                : new MediaStream();

            stream.addTrack(event.track);
        }

        remoteVideo.autoplay = true;
        remoteVideo.playsInline = true;
        remoteVideo.muted = true;
        remoteVideo.srcObject = stream;

        remoteVideo.onloadedmetadata = async () => {
            try {
                await remoteVideo.play();
                console.log("VIDEO_WEB: remote video play started");
            } catch (e) {
                console.warn("VIDEO_WEB: remote video play failed", e);
            }
        };
    };

    peerConnection.onicecandidate = (event) => {
        if (event.candidate) {
            sendSignal("ice-candidate", event.candidate);
        }
    };

    peerConnection.onconnectionstatechange = () => {
        console.log("VIDEO_WEB: connectionState =", peerConnection.connectionState);
    };

    peerConnection.oniceconnectionstatechange = () => {
        console.log("VIDEO_WEB: iceConnectionState =", peerConnection.iceConnectionState);
    };
}

async function createAndSendOffer() {
    const offer = await peerConnection.createOffer();
    await peerConnection.setLocalDescription(offer);
    sendSignal("offer", offer);
    console.log("VIDEO_WEB: offer sent");
}

async function handleOffer(offer) {
    if (!peerConnection) {
        await createPeerConnection();
    }

    await peerConnection.setRemoteDescription(new RTCSessionDescription(offer));
    await flushPendingCandidates();

    const answer = await peerConnection.createAnswer();
    await peerConnection.setLocalDescription(answer);
    sendSignal("answer", answer);

    console.log("VIDEO_WEB: answer sent");
}

async function handleAnswer(answer) {
    if (!peerConnection) return;

    await peerConnection.setRemoteDescription(new RTCSessionDescription(answer));
    await flushPendingCandidates();

    console.log("VIDEO_WEB: answer applied");
}

async function handleCandidate(candidate) {
    if (!peerConnection) return;

    if (!peerConnection.remoteDescription) {
        pendingCandidates.push(candidate);
        console.log("VIDEO_WEB: candidate queued");
        return;
    }

    await peerConnection.addIceCandidate(new RTCIceCandidate(candidate));
    console.log("VIDEO_WEB: ice candidate applied");
}

async function flushPendingCandidates() {
    while (pendingCandidates.length > 0) {
        const candidate = pendingCandidates.shift();
        await peerConnection.addIceCandidate(new RTCIceCandidate(candidate));
    }
}

function sendSignal(type, payload) {
    if (!stompClient || !stompClient.connected) return;

    const message = {
        type: type,
        roomId: roomId,
        senderId: currentUserId,
        senderName: currentUserName,
        payload: payload ? JSON.stringify(payload) : null
    };

    console.log("VIDEO_WEB: signal sent", message);
    stompClient.send("/app/video.signal", {}, JSON.stringify(message));
}

function closeConnection() {
    if (peerConnection) {
        peerConnection.close();
        peerConnection = null;
    }

    pendingCandidates = [];
    remoteVideo.srcObject = null;
    console.log("VIDEO_WEB: connection closed");
}

function stopLocalMedia() {
    if (localStream) {
        localStream.getTracks().forEach(track => track.stop());
        localStream = null;
    }

    if (localVideo) {
        localVideo.srcObject = null;
    }
}

function disconnectSocket() {
    if (stompClient) {
        try {
            stompClient.disconnect(() => {
                console.log("VIDEO_WEB: socket disconnected");
            });
        } catch (e) {
            console.warn("VIDEO_WEB: disconnect error", e);
        }
    }
}

async function performHangupAndExit() {
    if (isLeaving) return;
    isLeaving = true;

    hangupBtn.disabled = true;

    try {
        if (stompClient && stompClient.connected) {
            sendSignal("leave", null);
        }
    } catch (e) {
        console.warn("VIDEO_WEB: leave signal error", e);
    }

    closeConnection();
    stopLocalMedia();
    disconnectSocket();

    window.location.href = exitUrl;
}

function openReportModal() {
    if (!reportModal) return;
    reportModal.classList.add("open");
    document.body.style.overflow = "hidden";
}

function closeReportModal() {
    if (!reportModal) return;
    reportModal.classList.remove("open");
    document.body.style.overflow = "";
    setReportError(null);
}

function setReportError(message) {
    const el = document.getElementById("reportError");
    if (!el) return;

    if (!message) {
        el.style.display = "none";
        el.textContent = "";
        return;
    }

    el.style.display = "block";
    el.textContent = message;
}

toggleMicBtn.addEventListener("click", () => {
    if (!localStream) return;

    localStream.getAudioTracks().forEach(track => {
        track.enabled = !track.enabled;
    });
});

toggleCameraBtn.addEventListener("click", () => {
    if (!localStream) return;

    localStream.getVideoTracks().forEach(track => {
        track.enabled = !track.enabled;
    });
});

hangupBtn.addEventListener("click", async () => {
    if (isPsychologist) {
        openReportModal();
        return;
    }

    await performHangupAndExit();
});

if (closeReportBtn) {
    closeReportBtn.addEventListener("click", closeReportModal);
}

if (cancelReportBtn) {
    cancelReportBtn.addEventListener("click", closeReportModal);
}

if (reportModal) {
    reportModal.addEventListener("click", function (e) {
        if (e.target === reportModal) {
            closeReportModal();
        }
    });
}

document.addEventListener("keydown", function (e) {
    if (e.key === "Escape" && reportModal && reportModal.classList.contains("open")) {
        closeReportModal();
    }
});

if (saveReportBtn) {
    saveReportBtn.addEventListener("click", async function () {
        if (!slotId) {
            setReportError("Не удалось определить консультацию");
            return;
        }

        const emotionalStateBefore = document.getElementById("emotionalStateBefore").value;
        const emotionalStateAfter = document.getElementById("emotionalStateAfter").value;
        const sessionNotes = document.getElementById("sessionNotes").value.trim();
        const recommendations = document.getElementById("recommendations").value.trim();
        const followUpNeeded = document.getElementById("followUpNeeded").checked;

        if (!sessionNotes) {
            setReportError("Заполните заметки по консультации");
            return;
        }

        setReportError(null);
        saveReportBtn.disabled = true;
        hangupBtn.disabled = true;

        try {
            const reportResponse = await fetch(`/video/consultations/${slotId}/report`, {
                method: "POST",
                headers: {
                    "Content-Type": "application/json",
                    "Accept": "application/json"
                },
                body: JSON.stringify({
                    emotionalStateBefore: emotionalStateBefore ? Number(emotionalStateBefore) : null,
                    emotionalStateAfter: emotionalStateAfter ? Number(emotionalStateAfter) : null,
                    sessionNotes: sessionNotes,
                    recommendations: recommendations,
                    followUpNeeded: followUpNeeded
                })
            });

            if (!reportResponse.ok) {
                const text = await reportResponse.text();
                throw new Error(text || "Не удалось сохранить отчёт");
            }

            const finishResponse = await fetch(`/video/consultations/${slotId}/finish`, {
                method: "POST",
                headers: {
                    "Accept": "application/json"
                }
            });

            if (!finishResponse.ok) {
                const text = await finishResponse.text();
                throw new Error(text || "Отчёт сохранён, но не удалось завершить консультацию");
            }

            await performHangupAndExit();
        } catch (e) {
            console.error(e);
            setReportError(e.message || "Ошибка при сохранении отчёта");
            hangupBtn.disabled = false;
        } finally {
            saveReportBtn.disabled = false;
        }
    });
}

window.addEventListener("beforeunload", () => {
    if (stompClient && stompClient.connected && !isLeaving) {
        sendSignal("leave", null);
    }

    closeConnection();
    stopLocalMedia();
});

(async function start() {
    try {
        await initMedia();
        connectSocket();
    } catch (e) {
        console.error("VIDEO_WEB: start failed", e);
        alert("Не удалось запустить видеочат. Проверьте доступ к камере и микрофону.");
    }
})();