import { useCallback, useEffect, useRef, useState } from 'react'
import Footer from '../include/Footer'
import TalkHeader from '../include/TalkHeader'
import { Button, Card, Col, Container, Form, Row } from 'react-bootstrap'

const SimpleWebSocket = () => {
  // 대화목록
  const [messages, setMessages] = useState([])
  // 입력받은 메세지
  const [newMessage, setNewMessage] = useState('')
  // 소켓에 연결 상태 체크
  const [connected, setConnected] = useState(false)
  const wsRef = useRef(null) // 웹소켓 객체를 참조하는 변수
  const talkBoxRef = useRef(null) // 채팅 박스를 참조하는 변수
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
  // 소켓 연결
  useEffect(()=>{
    if(!wsRef.current){
      const ws = new WebSocket("ws://localhost:8000/connect")
      wsRef.current = ws

      ws.onopen = () => {
        console.log("연결 성공");
        setConnected(true)
      }
      ws.onmessage = (e) => {
        setMessages((prev) => [...prev, e.data])
      }
      ws.onclose = () => {
        console.log("연결 종료");
        setConnected(false);
        wsRef.current = null
      }
      ws.onerror = (err) => {
        console.error("웹소켓 error", err);
      }
    } // end of if
    // 화면을 빠져(unmount) 나갔을 때 연결 종료
    return () => {
      if(wsRef.current){
        wsRef.current.close()
        wsRef.current = null
        
      }
    }
  },[])
  const sendMessage = useCallback(() => {
    const msg = newMessage.trim()
    if(!msg || !wsRef.current || wsRef.current.readyState !== WebSocket.OPEN){
      return; // 조건을 만족하면 sendMessage를 빠져나간다
    }
    wsRef.current.send(msg)
    setNewMessage('')
  },[newMessage])
  const handleSubmit = (/* value */e) => {
    /* setMessage(value) */
    e.preventDefault()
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
                {messages.map((msg, index) => (
                  <div key={index}>{msg}</div>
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