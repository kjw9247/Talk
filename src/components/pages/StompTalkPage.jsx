import { Client } from '@stomp/stompjs'
import React, { useCallback, useEffect, useRef, useState } from 'react'
import { useParams } from 'react-router-dom'
import SockJS from 'sockjs-client'
import Footer from '../include/Footer'
import { Button, Card, Col, Container, Form, Row } from 'react-bootstrap'
import TalkHeader from '../include/TalkHeader'

const StompTalkPage = () => {
  const { roomId } = useParams() // PathVariable 값 받아오기
  // 메세지 목록을 담기
  const [messages, setMessages] = useState([])
  // 사용자가 새로 입력한 메시지 담기
  const [newMessage, setNewMessage] = useState('')
  // 인증 후에만 연결상태를 on시킬 거라서 상태관리 훅
  const [connected, setConnected] = useState(false)
  // 보내는 사람의 이메을 주소
  const senderEmail = localStorage.getItem("email")||""; // 본인의 이메일 정보 담기
  const token = localStorage.getItem("token")||""; // Bearer 토큰

  const clientRef = useRef(/** @type {import('@stomp/stomp.js').Client|null} */ null)
  const subscriptionRef = useRef(null)
  // 스크롤 처리 영역
  const talkBoxRef = useRef(null)
  // 스크롤 하단으로 이동하기 - 메세지가 변경될 때 마다 새로 생성할 필요 없음
  const scrollToBottom = useCallback(()=>{
    if(talkBoxRef.current){
      talkBoxRef.current.scrollTop = talkBoxRef.current.scrollHeight
    }
  },[])
  // 메시지 추가될 때 마다 스크롤 바 하단에 고정하기
  useEffect(()=>{
    scrollToBottom()
  },[messages, scrollToBottom])
  // 연결 & 구독
  useEffect(()=>{
    const client = new Client({
    // SockJS사용 (백엔드 엔드포인트 지정함)
    // 백엔드 측에 요청을 위해 http 엔드 포인트를 사용하기 위해서 추가함
    webSocketFactory: () => new SockJS('http://localhost:8000/connect'),
    // 헤더에 Bearer를 붙이고사용자 토큰을 붙여서 요청을 해야한다
    connectHeaders: {
      Authorization: `Bearer ${token}`,
    },
    debug: (str) => console.log(str),
    reconnectDelay: 5000, // 재연결(옵션)
    onConnect: () => {
      // 1. 먼저 연결을 하고 성공하면 subscribe를 보내자
      setConnected(true)
      // 단톡방 ID가 1인 토픽에 대해서만 구독을 처리함
      subscriptionRef.current = client.subscribe(`/topic/1`, (frame) => {
        console.log(frame.body);
        try {
          const body = JSON.parse(frame.body)
          setMessages((prev) => [...prev, body])
        } catch (error) {
          setMessages((prev) => [
            ...prev, {senderEmail: "system", message: frame.body}
          ])
        }
      })
    },
    onStompError: (frame) => {
      console.error("Broker error : ", frame.headers["messages"], frame.body);
    },
    onWebSocketClose: () => {
      setConnected(false)
    }
  }) // end of Client 생성부
    client.activate()
    clientRef.current = client
    // 언마운트시 구독과 연결을 해제 하기
    return () => {
      try {
        subscriptionRef.current?.unsubscribe()
      } catch (error) {
        console.error("error" + error);
      }// end of try..catch
      client.deactivate()
      // 최초 참조하던 객체를 초기화 할 때 한번 더 null치환해주기
      // clientRef가 참조하는 객체는 쓰레기 값이다
      clientRef.current = null
    }
  },[token]) // end of useEffect
  const sendMessage = useCallback(() => {
    const msg = newMessage.trim()
    // 사용자가 입력한 메세지 정보와 8000번 서버와의 연결 상태 검증
    if(!msg || !clientRef.current?.connected) return 
    const message = {
      senderEmail: senderEmail,
      messages: msg
    }
    // 사용자가 입력한 메세지를 객체 리터럴로 감싸서 메세지 발행 처리
    clientRef.current.publish({
      destination: "/publish/1",
      body: JSON.stringify(message), // JSON을 문자열로 전환
      headers: {} // 필요시 헤더 정보를 추가 해줌
      })
      setNewMessage('')
  },[newMessage, senderEmail])

  // sendMessage는 언제 누가 호출하는걸까
  // 사용자가 메세지를 입력한 후에 엔터를 치면 전송이벤트가 발동

    const handleSubmit = (event) => {
      event.prevent.default()// 기본 이벤트 전이 방어
      sendMessage()
    }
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
                  ref={talkBoxRef}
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
  )
}

export default StompTalkPage