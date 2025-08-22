import React, { useCallback, useEffect, useRef, useState } from 'react'
import { Container, Row, Col, Card, Button, Form } from "react-bootstrap";
import TalkHeader from '../include/TalkHeader';
import Footer from '../include/Footer';

const SimpleWebSocket = () => {
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState("");
  const [connected, setConnected] = useState(false);

  const wsRef = useRef(null);
  const talkBoxRef = useRef(null);

  // 스크롤 하단으로 이동
  const scrollToBottom = useCallback(() => {
    if (talkBoxRef.current) {
      talkBoxRef.current.scrollTop = talkBoxRef.current.scrollHeight;
    }
  }, []);  
  // WebSocket 연결
  useEffect(() => {
    if (!wsRef.current) {
      const ws = new WebSocket("ws://localhost:8080/connect");
      wsRef.current = ws;

      ws.onopen = () => {
        console.log("연결 성공");
        setConnected(true);
      };

      ws.onmessage = (evt) => {
        setMessages((prev) => [...prev, evt.data]);
      };

      ws.onclose = () => {
        console.log("연결 종료");
        setConnected(false);
        wsRef.current = null;
      };

      ws.onerror = (err) => {
        console.error("WS error:", err);
      };
    }

    // 언마운트 시 연결 종료 - 즉 화면을 닫았을 때도 연결 종료처리함
    return () => {
      if (wsRef.current) {
        wsRef.current.close();
        wsRef.current = null;
      }
    };
  }, []);
  // 메시지 추가될 때마다 스크롤 하단 고정
  useEffect(() => {
    scrollToBottom();
  }, [messages, scrollToBottom]);

  const sendMessage = useCallback(() => {
    const text = newMessage.trim();
    if (!text || !wsRef.current || wsRef.current.readyState !== WebSocket.OPEN) return;
    wsRef.current.send(text);
    setNewMessage("");
  }, [newMessage]);

  const handleSubmit = (e) => {
    e.preventDefault();
    sendMessage();
  };  
  return (
    <>
      <TalkHeader />
      <hr />
      <Container>
        <Row className="justify-content-center">
          <Col xs={12} md={8}>
            <Card>
              <Card.Header className="text-center h5">채팅</Card.Header>
              <Card.Body>
                <div ref={talkBoxRef} className="chat-box"
                  style={{
                    height: 300,
                    overflowY: "auto",
                    border: "1px solid #ddd",
                    marginBottom: 10,
                    textAlign: "left",
                    padding: 8,
                    borderRadius: 4
                  }}
                >
                  {messages.map((msg, idx) => (
                    <div key={idx}>{msg}</div>
                  ))}
                </div>

                <Form onSubmit={handleSubmit}>
                  <Form.Control
                    type="text"
                    value={newMessage}
                    onChange={(e) => setNewMessage(e.target.value)}
                    placeholder="message 입력"
                    disabled={!connected}
                  />
                  <Button
                    type="submit"
                    className="mt-2 w-100"
                    variant="primary"
                    disabled={!connected || newMessage.trim() === ""}
                  >
                    전송
                  </Button>
                </Form>

                <div className="mt-2" style={{ fontSize: 12, color: connected ? "#2e7d32" : "#d32f2f" }}>
                  상태: {connected ? "연결됨" : "연결 끊김"}
                </div>
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>    
      <Footer />
    </>
  )
}

export default SimpleWebSocket

/*
1.연결 성공하면에 대한 로직을 짜본다
2.메시지가 들어오면에 대한 코드 짜본다
3.연락 끊기면에 대한 코드 보인다
*/