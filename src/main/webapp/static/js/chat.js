(function() {
    var ctx = window.contextPath || '';
    var username = window.chatUsername || 'Anonymous';
    var protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    var wsUrl = protocol + '//' + window.location.host + ctx + '/chat/' + encodeURIComponent(username);

    var messagesEl = document.getElementById('chat-messages');
    var form = document.getElementById('chat-form');
    var input = document.getElementById('chat-input');
    var ws;

    function connect() {
        ws = new WebSocket(wsUrl);
        ws.onmessage = function(e) {
            try {
                var msg = JSON.parse(e.data);
                appendMessage(msg.sender, msg.content, msg.timestamp, msg.sender === 'system');
            } catch (err) {
                console.error(err);
            }
        };
        ws.onclose = function() {
            setTimeout(connect, 3000);
        };
    }

    function appendMessage(sender, content, timestamp, isSystem) {
        var div = document.createElement('div');
        div.className = 'chat-msg' + (isSystem ? ' chat-msg-system' : '');
        var senderSpan = document.createElement('span');
        senderSpan.className = 'chat-sender';
        senderSpan.textContent = sender;
        var contentSpan = document.createElement('span');
        contentSpan.className = 'chat-content';
        contentSpan.textContent = content;
        div.appendChild(senderSpan);
        div.appendChild(contentSpan);
        messagesEl.appendChild(div);
        messagesEl.scrollTop = messagesEl.scrollHeight;
    }

    form.addEventListener('submit', function(e) {
        e.preventDefault();
        var text = (input.value || '').trim();
        if (!text) return;
        if (ws && ws.readyState === WebSocket.OPEN) {
            ws.send(text);
        }
        input.value = '';
    });

    connect();
})();
