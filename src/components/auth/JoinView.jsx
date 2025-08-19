import React, { useState } from 'react'
import Header from '../include/Header'
import Footer from '../include/Footer'
import { Link, useNavigate } from 'react-router-dom'
import axios from 'axios'

const JoinView = () => {
  const navigate = useNavigate()
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const handleName = (value) => {
    setName(value)
  }
  const handleEmail = (value) => {
    setEmail(value)
  }
  const handlePassword = (value) => {
    setPassword(value)
  }
  const handleJoin = async() => {
    // 사용자가 입력한 파라미터 값 - @RequestBody
      const member = {
        name,
        email,
        password
      }
      try {
        const res = await axios({
          method: "post",
          url: "http://localhost:8000/member/insert",
          data: member
        }) 
        console.log(res);
        // 회원가입이 성공하며 로그인 화면으로 이동한다
        navigate("/login")
      } catch (error) {
        console.error("회원가입 실패 !!!", error);
    }
  }// end of handleJoin
  return (
    <>
      <Header />
        <div className="row my-5 justify-content-center">
          <div className="col-8 col-md-6 col-lg-4">
            <h3 className="text-center mb-5">회원가입</h3>
            <form id="join" method="post">
              <div className="input-group my-2">
                <div className="input-group-text">이&nbsp;&nbsp;&nbsp;&nbsp;름</div>
                <input onChange={(e)=>{handleName(e.target.value)}} className="form-control" id="name"/>
              </div>
              <div className="input-group my-2">
                <div className="input-group-text">이 메 일</div>
                <input onChange={(e)=>{handleEmail(e.target.value)}} className="form-control" 
                id="email" autoComplete='new-email'/>
              </div>
              <div className="input-group">
                <div className="input-group-text">비밀번호</div>
                <input className="form-control"  onChange={(e)=>{handlePassword(e.target.value)}} 
                  id="password" type="password" autoComplete='new-password'
                />
              </div>
              <div className="my-3">
                <button onClick={handleJoin} type="button" className="btn btn-success w-100">회원가입</button>
              </div>
              <div className="text-end mt-3">
                <Link to="/login">로그인</Link>
              </div>
            </form>
          </div>
        </div>
      <Footer />
    </>
  )
}

export default JoinView