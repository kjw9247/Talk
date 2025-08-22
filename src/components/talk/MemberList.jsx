import axios from 'axios'
import React, { useEffect, useState } from 'react'
import MemberRow from './MemberRow'
import Header from '../include/Header'
import Footer from '../include/Footer'

const MemberList = () => {

  const [members, setMemebers] = useState([])
  const getMemberList = async() => {
    const params = {}
    const res = await axios.get("http://localhost:8000/member/list",{params})
    setMemebers(res.data)
  }
  useEffect(()=>{
    getMemberList()
  },[])

  return (
    <>
      <Header />
      <div className="container">
        <div className="page-header">
          <h2>
            회원<small>목록</small>
          </h2>
          <hr />
        </div>
        <div className="test-list">
          <table className="table table-hover">
            <thead>
              <tr>
                <th>ID</th>
                <th>이름</th>
                <th>email</th>
                <th>채팅</th>
              </tr>
            </thead>
            {/* 데이터셋 연동하기 */}
            {/* props로 넘어온 상태값이 빈 깡통이면 실행하지 않기 */}
            <tbody>
              {members &&
                Object.keys(members).map((key) => (
                  <MemberRow key={key} member={members[key]} />
                ))}
            </tbody>
            {/* 데이터셋 연동하기 */}
          </table>
        </div>
      </div>
      <Footer />
    </>
  )
}

export default MemberList