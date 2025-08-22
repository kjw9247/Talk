import React, { useCallback, useEffect, useRef, useState } from "react";
import { Container, Row, Col, Card, Button, Form } from "react-bootstrap";
import TalkHeader from "../include/TalkHeader";
import Footer from "../include/Footer";
import SockJS from "sockjs-client";
import { Client } from "@stomp/stompjs";
import { useParams } from "react-router-dom";

const StompTalkPageOld = () => {
  const { roomId } = useParams();
  const [messages, setMessages] = useState([]);
  const [newMessage, setNewMessage] = useState("");
  const [connected, setConnected] = useState(false);

  const senderEmail = localStorage.getItem("email") || ""; // 본인 이메일
  const token = localStorage.getItem("token") || ""; // Bearer 토큰

  const clientRef2 = useRef(null); // STOMP Client
  const clientRef = useRef(
    /** @type {import('@stomp/stompjs').Client|null} */ null
  );
  const subscriptionRef = useRef(null); // 구독 핸들
  const chatBoxRef = useRef(null); // 스크롤 영역

  const scrollToBottom = useCallback(() => {
    if (chatBoxRef.current) {
      chatBoxRef.current.scrollTop = chatBoxRef.current.scrollHeight;
    }
  }, []);

  // 메시지 추가 시 스크롤 하단
  useEffect(() => {
    scrollToBottom();
  }, [messages, scrollToBottom]);

  // 연결 & 구독
  useEffect(() => {
    const client = new Client({
      // SockJS 사용 (백엔드: /connect 엔드포인트)
      //socketjs는 websocket을 내장한 향상된 js 라이브러리이다
      //http엔드포인트를 사용한다

      webSocketFactory: () => new SockJS(`http://localhost:8080/connect`),
      connectHeaders: {
        Authorization: `Bearer ${token}`,
      },
      debug: (str) => console.log(str),
      reconnectDelay: 5000, // 재연결 (옵션)
      onConnect: () => {
        //1.일단 커넥트 먼저 하고 성공하면 subscribe보낸다
        setConnected(true);
        // 방 ID가 1인 토픽 구독
        subscriptionRef.current = client.subscribe(`/topic/1`, (frame) => {
          console.log(frame.body);
          try {
            const body = JSON.parse(frame.body);
            setMessages((prev) => [...prev, body]);
          } catch {
            // 서버가 문자열을 보낼 수도 있으니 대비
            setMessages((prev) => [
              ...prev,
              { senderEmail: "system", message: frame.body },
            ]);
          }
        });
      },
      onStompError: (frame) => {
        console.error("Broker error:", frame.headers["message"], frame.body);
      },
      onWebSocketClose: () => {
        setConnected(false);
      },
    });

    client.activate();
    clientRef.current = client;

    // 언마운트 시 구독/연결 해제
    return () => {
      try {
        subscriptionRef.current?.unsubscribe();
      } catch {}
      client.deactivate();
      clientRef.current = null;
    };
  }, [token]);

  const sendMessage = useCallback(() => {
    const text = newMessage.trim();
    if (!text || !clientRef.current?.connected) return;

    const message = {
      senderEmail,
      message: text,
    };

    clientRef.current.publish({
      destination: "/publish/1",
      body: JSON.stringify(message), //JSON으로 변환하기
      headers: {}, // 필요 시 헤더 추가
    });

    setNewMessage("");
  }, [newMessage, senderEmail]);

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
                <div
                  ref={chatBoxRef}
                  className="chat-box"
                  style={{
                    height: 300,
                    overflowY: "auto",
                    border: "1px solid #ddd",
                    marginBottom: 10,
                    textAlign: "left",
                    padding: 8,
                    borderRadius: 4,
                  }}
                >
                  {messages.map((msg, idx) => {
                    const mine = msg.senderEmail === senderEmail;
                    return (
                      <div
                        key={idx}
                        className={`chat-message ${mine ? "sent" : "received"}`}
                        style={{
                          marginBottom: 10,
                          textAlign: mine ? "right" : "left",
                        }}
                      >
                        <strong>{msg.senderEmail}: </strong> {msg.message}
                      </div>
                    );
                  })}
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

                <div
                  className="mt-2"
                  style={{
                    fontSize: 12,
                    color: connected ? "#2e7d32" : "#d32f2f",
                  }}
                >
                  상태: {connected ? "연결됨" : "연결 끊김"}
                </div>
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>
      <Footer />
    </>
  );
};

export default StompTalkPageOld;
