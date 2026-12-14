let stompClient = null;

const MIRROR_ROOM_ID = "1408";
const chatLineElementId = "chatLine";
const roomIdElementId = "roomId";
const messageElementId = "message";

const roomIdValue = () => document.getElementById(roomIdElementId).value.trim();

const setConnected = (connected) => {
    document.getElementById("connect").disabled = connected;
    document.getElementById("disconnect").disabled = !connected;
    document.getElementById(roomIdElementId).disabled = connected;
    updateSendAvailability();
};

const updateSendAvailability = () => {
    const mirror = roomIdValue() === MIRROR_ROOM_ID;
    const connected = stompClient !== null;
    document.getElementById("send").disabled = !connected || mirror;
    document.getElementById(messageElementId).disabled = mirror;
    document.getElementById("roomHint").hidden = !mirror;
};

const clearChat = () => {
    document.getElementById(chatLineElementId).replaceChildren();
};

const connect = () => {
    const roomId = roomIdValue();
    if (!roomId) {
        return;
    }
    clearChat();
    stompClient = Stomp.over(new SockJS("/gs-guide-websocket"));
    stompClient.connect({}, (frame) => {
        setConnected(true);
        const userName = frame.headers["user-name"];
        const topicName = `/topic/response.${roomId}`;
        stompClient.subscribe(topicName, (message) => showMessage(JSON.parse(message.body).messageStr));
        stompClient.subscribe(`/user/${userName}${topicName}`, (message) => showMessage(JSON.parse(message.body).messageStr));
    });
};

const disconnect = () => {
    if (stompClient !== null) {
        stompClient.disconnect();
        stompClient = null;
    }
    setConnected(false);
};

const sendMsg = () => {
    const roomId = roomIdValue();
    if (roomId === MIRROR_ROOM_ID || stompClient === null) {
        return;
    }
    const message = document.getElementById(messageElementId).value;
    if (!message.trim()) {
        return;
    }
    stompClient.send(`/app/message.${roomId}`, {}, JSON.stringify({messageStr: message}));
    document.getElementById(messageElementId).value = "";
};

const showMessage = (message) => {
    const row = document.createElement("tr");
    const cell = document.createElement("td");
    cell.textContent = message;
    row.appendChild(cell);
    document.getElementById(chatLineElementId).appendChild(row);
};

document.addEventListener("DOMContentLoaded", () => {
    document.getElementById(roomIdElementId).addEventListener("input", updateSendAvailability);
    updateSendAvailability();
});
