// src/pages/GroupTalkPage.jsx
import React, { useEffect, useState, useCallback } from "react";
import { Container, Row, Col, Card, Table, Button, Modal, Form, Spinner } from "react-bootstrap";
import axios from "axios";
import { useNavigate } from "react-router-dom";
import TalkHeader from "../include/TalkHeader";
import Footer from "../include/Footer";

const GroupTalkPage = () => {
  const [email, setEmail] = useState('')
  const [chatRoomList, setChatRoomList] = useState([]);
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [newRoomTitle, setNewRoomTitle] = useState("");
  const [loading, setLoading] = useState(false);
  const [creating, setCreating] = useState(false);

  const navigate = useNavigate();
  const BASE_URL = process.env.REACT_APP_SPRING_IP;
  const token = window.localStorage.getItem("token")
  const loadChatRooms = useCallback(async () => {
    setLoading(true);
    try {
      const res = await axios({
        method: "get",
        url: `${BASE_URL}/talk/room/group/list`,
        headers: {Authorization: `Bearer ${token}`}
      })
      setChatRoomList(res.data);
    } catch (err) {
      console.error("채팅방 목록 조회 실패:", err);
      setChatRoomList([]);
    } finally {
      setLoading(false);
    }
  }, [BASE_URL]);

  useEffect(() => {
    // 화면에 들어오자마자 실행
    loadChatRooms();
    setEmail(window.localStorage.getItem("email"))
  }, [loadChatRooms]);

  const handleCreateRoom = async () => {
    const member = {
      email: window.localStorage.getItem("email"),
      roomName: newRoomTitle
    }
    if (!newRoomTitle.trim()) return;
    setCreating(true);
    try {
      // Vue 코드와 동일한 쿼리스트링 방식
      await axios({
        method: "post",
        url: `${BASE_URL}/talk/room/group/create?roomName=${encodeURIComponent(newRoomTitle)}`,
        headers: {Authorization: `Bearer ${token}`},
        data: member
      });
      setShowCreateModal(false);
      setNewRoomTitle("");
      await loadChatRooms();
    } catch (err) {
      console.error("채팅방 생성 실패:", err);
    } finally {
      setCreating(false);
    }
  };

  const joinChatRoom = async (roomId) => {
    console.log("joinChatRoom : "+roomId);
    const joinTalk = {
      roomId: roomId,
      email: email
    }
    try {
      await axios({
        method: 'post',
        url: `${BASE_URL}/talk/room/group/${roomId}/join`,
        headers: {Authorization: `Bearer ${token}`},
        data: joinTalk
    });
      navigate(`/stomp/talk/${roomId}`);
    } catch (err) {
      console.error("채팅방 참여 실패:", err);
    }
  };

  return (
    <>
    <TalkHeader />
    <Container className="mt-4">
      <Row className="justify-content-center">
        <Col xs={12} md={10} lg={8}>
          <Card>
            <Card.Header className="text-center">
              <div className="d-flex align-items-center justify-content-between">
                <div className="flex-grow-1 text-center fw-bold">채팅방목록</div>
                <div className="ms-3">
                  <Button variant="secondary" onClick={() => setShowCreateModal(true)}>
                    채팅방만들기
                  </Button>
                </div>
              </div>
            </Card.Header>
            <Card.Body>
              {loading ? (
                <div className="d-flex justify-content-center py-4">
                  <Spinner animation="border" />
                </div>
              ) : (
                <Table striped hover responsive>
                  <thead>
                    <tr>
                      <th style={{ width: 100 }}>방번호</th>
                      <th>방제목</th>
                      <th style={{ width: 120 }}>채팅</th>
                    </tr>
                  </thead>
                  <tbody>
                    {chatRoomList.length === 0 ? (
                      <tr>
                        <td colSpan={3} className="text-center text-muted">
                          채팅방이 없습니다.
                        </td>
                      </tr>
                    ) : (
                      chatRoomList.map((chat) => (
                        <tr key={chat.roomId}>
                          <td>{chat.roomId}</td>
                          <td>{chat.roomName}</td>
                          <td>
                            <Button variant="primary" onClick={() => joinChatRoom(chat.roomId)}>
                              참여하기
                            </Button>
                          </td>
                        </tr>
                      ))
                    )}
                  </tbody>
                </Table>
              )}
            </Card.Body>
          </Card>
        </Col>
      </Row>

      {/* 채팅방 생성 모달 */}
      <Modal show={showCreateModal} onHide={() => setShowCreateModal(false)} centered>
        <Modal.Header closeButton>
          <Modal.Title>채팅방 만들기</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <Form
            onSubmit={(e) => {
              e.preventDefault();
              handleCreateRoom();
            }}
          >
            <Form.Group className="mb-3">
              <Form.Label>방제목</Form.Label>
              <Form.Control
                type="text"
                placeholder="방 제목을 입력하세요"
                value={newRoomTitle}
                onChange={(e) => setNewRoomTitle(e.target.value)}
                autoFocus
              />
            </Form.Group>
            <div className="d-flex justify-content-end gap-2">
              <Button variant="secondary" onClick={() => setShowCreateModal(false)}>
                취소
              </Button>
              <Button type="submit" variant="primary" disabled={creating || !newRoomTitle.trim()}>
                {creating ? "생성 중..." : "생성"}
              </Button>
            </div>
          </Form>
        </Modal.Body>
      </Modal>
    </Container>
    <Footer />
    </>
  );
};

export default GroupTalkPage;
