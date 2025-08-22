// src/pages/MyTalkPage.jsx
import React, { useEffect, useState, useCallback } from "react";
import axios from "axios";
import { useNavigate } from "react-router-dom";
import TalkHeader from "../include/TalkHeader";
import Footer from "../include/Footer";
import { Container } from "react-bootstrap";

export default function MyTalkPage() {
  const navigate = useNavigate();
  const [chatList, setChatList] = useState([]);
  const [loading, setLoading] = useState(true);
  const [errMsg, setErrMsg] = useState("");

  const token = localStorage.getItem("token") || "";


  // 내 채팅방 목록 불러오기
  const fetchMyRooms = async () => {
    setLoading(true);
    setErrMsg("");
    try {
      const res = await axios.get(`${process.env.REACT_APP_SPRING_IP}/talk/my/rooms`, {
        headers: {Authorization: `Bearer ${token}`},
      });
      setChatList(Array.isArray(res.data) ? res.data : []);
    } catch (err) {
      console.error(err);
      setErrMsg("채팅방 목록을 불러오는 중 문제가 발생했습니다.");
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchMyRooms();
  }, []);

  // 입장
  const enterChatRoom = useCallback(
    (roomId) => {
      navigate(`/stomp/talk/${roomId}`);
    },
    [navigate]
  );

  // 나가기 (그룹 채팅만)
  const leaveChatRoom = (
    async (roomId) => {
      if (!window.confirm("해당 채팅방을 나가시겠습니까?")) return;
      const member = {
        email: window.localStorage.getItem("email")
      }
      try {
        await axios({
          method: "delete",
          url: `${process.env.REACT_APP_SPRING_IP}/talk/room/group/${roomId}/leave`,
          headers: {Authorization: `Bearer ${token}`},
          params: member
        });
        setChatList((prev) => prev.filter((c) => c.roomId !== roomId));
      } catch (err) {
        console.error(err);
        alert("채팅방 나가기에 실패했습니다.");
      }
    }
  )
  return (
    <>
    <TalkHeader />
    <Container>
      <div
        style={{
          border: "1px solid #eee",
          borderRadius: 12,
          boxShadow: "0 2px 8px rgba(0,0,0,0.06)",
          overflow: "hidden",
        }}
      >
        <div style={{
            padding: "16px 20px",
            borderBottom: "1px solid #f0f0f0",
            textAlign: "center",
            fontSize: 20,
            fontWeight: 700,
          }}
        >
          내채팅 목록
        </div>

        <div style={{ padding: 16 }}>
          {loading ? (
            <div>불러오는 중…</div>
          ) : errMsg ? (
            <div style={{ color: "crimson" }}>{errMsg}</div>
          ) : chatList.length === 0 ? (
            <div>참여 중인 채팅방이 없습니다.</div>
          ) : (
            <div style={{ overflowX: "auto" }}>
              <table
                style={{
                  width: "100%",
                  borderCollapse: "collapse",
                }}
              >
                <thead>
                  <tr>
                    <th
                      style={{
                        textAlign: "left",
                        padding: "10px 8px",
                        borderBottom: "1px solid #eee",
                      }}
                    >
                      채팅방 이름
                    </th>
                    <th
                      style={{
                        textAlign: "center",
                        padding: "10px 8px",
                        borderBottom: "1px solid #eee",
                        width: 140,
                      }}
                    >
                      읽지 않은 메시지
                    </th>
                    <th
                      style={{
                        textAlign: "left",
                        padding: "10px 8px",
                        borderBottom: "1px solid #eee",
                        width: 220,
                      }}
                    >
                      액션
                    </th>
                  </tr>
                </thead>
                <tbody>
                  {chatList.map((chat) => {
                    const isGroup = chat.isGroupChat !== "N"; // 'N'이면 개인/1:1로 가정
                    return (
                      <tr key={chat.roomId}>
                        <td style={{ padding: "10px 8px", borderBottom: "1px solid #f7f7f7" }}>
                          {chat.roomName}
                        </td>
                        <td style={{ padding: "10px 8px", borderBottom: "1px solid #f7f7f7", textAlign: "center" }}>
                          {chat.unReadCount ?? 0}
                        </td>
                        <td style={{ padding: "10px 8px", borderBottom: "1px solid #f7f7f7" }}>
                          <button
                            onClick={() => enterChatRoom(chat.roomId)}
                            style={{
                              padding: "8px 12px",
                              borderRadius: 8,
                              border: 0,
                              background: "#3b82f6",
                              color: "#fff",
                              cursor: "pointer",
                              marginRight: 8,
                            }}
                          >
                            입장
                          </button>
                          <button
                            onClick={() => leaveChatRoom(chat.roomId)}
                            disabled={!isGroup}
                            style={{
                              padding: "8px 12px",
                              borderRadius: 8,
                              border: 0,
                              background: isGroup ? "#6b7280" : "#cbd5e1",
                              color: "#fff",
                              cursor: isGroup ? "pointer" : "not-allowed",
                            }}
                            title={isGroup ? "" : "그룹 채팅에서만 나가기가 가능합니다."}
                          >
                            나가기
                          </button>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </Container>
    <Footer />
    </>
  );
}
