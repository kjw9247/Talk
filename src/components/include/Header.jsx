import { useEffect, useState } from "react"
import { Carousel } from "react-bootstrap"
import { Link, useNavigate } from "react-router-dom"

const Header = ({isTokenExpired}) => {
  const navigate = useNavigate()
  //로그인 상태 관리
  const [isLoggedIn, setIsLoggedIn] = useState(false)
  const [myName, setMyname] = useState('')
  //토큰 생성이 어디서 되었나? -> GoogleRedirect.jsx
  useEffect(()=>{
    const token = window.localStorage.getItem("token")
    const name = window.localStorage.getItem("name")
    if(token){
      setIsLoggedIn(true)//로그아웃버튼이 보인다.
      setMyname(name)
    }
  },[])
  //로그아웃버튼을 클릭했을 때 호출
  const onLogout = () => {
    //상태값을 !을 붙여서 true-> false, false-> true
    setIsLoggedIn(!isLoggedIn)
    //8000번에서 생성된 세션이나 쿠키는 사용이 불가하다.
    //세션이나 쿠키를 사용해서는 인증/인가 처리가 불가함
    //토큰을 사용하면 가능하다.
    //로그인이 유지되어야 할 때와 로그인을 해제할 때
    //토큰이 파기되면 로그인이 해제되었다. -> 권한을 잃었다
    window.localStorage.clear()
    navigate("/login")
  }
  return (
    <>
      <nav className="navbar navbar-expand-lg bg-body-tertiary">
        <div className="container-fluid">
          <a className="navbar-brand" href="#">
            <img src="/images/testimonial/man4.png" alt="Avatar Logo" style={{"width":"40px"}} className="rounded-pill" /> 
          </a>
          <button className="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#navbarSupportedContent" aria-controls="navbarSupportedContent" aria-expanded="false" aria-label="Toggle navigation">
            <span className="navbar-toggler-icon"></span>
          </button>
          <div className="collapse navbar-collapse" id="navbarSupportedContent">
            <ul className="navbar-nav me-auto mb-2 mb-lg-0">
              <li className="nav-item">
                <Link className="nav-link active" to="/">Home</Link>
              </li>
              <li className="nav-item dropdown">
                <Link className="nav-link" to="/mytalk">MyTalk</Link>
              </li>
              <li className="nav-item dropdown">
                <Link className="nav-link" to="/member">회원목록</Link>
              </li>
              <li className="nav-item dropdown">
                <Link className="nav-link" to="/group/list">
                  채팅방목록
                </Link>
              </li>
              <li className="nav-item" id="cart" style={{"display": "none"}}>
                <Link className="nav-link" to="/cart">장바구니</Link>
              </li>        
              <li className="nav-item" id="mypage" style={{"display": "none"}}>
                <Link className="nav-link" to="/mypage">MyPage</Link>
              </li>        
            </ul>
            {/*로그인, 로그아웃, 로그인한 이메일주소*/}
            <div className="d-flex">
              <ul className="navbar-nav me-auto mb-2 mb-lg-0">
            {!isLoggedIn && (                
                <li className="nav-item" id="login">
                  <Link className="nav-link active" to="/login">로그인</Link>
                </li>      
            )}
            {isLoggedIn && (      
              <>      
                <li className="nav-item" id="myEmail">
                  <Link className="nav-link">{myName} 님.</Link>
                </li>              
                <li className="nav-item" id="logout">
                  <Link className="nav-link" onClick={onLogout}>로그아웃</Link>
                </li>
              </>
            )}  
              </ul>
            </div>
            {/*로그인, 로그아웃, 로그인한 이메일주소*/}
          </div>
        </div>
      </nav>

      <Carousel>
        <Carousel.Item>
          <img className="d-block w-100" src="/images/header01.png" alt="first slide" />
        </Carousel.Item>
        <Carousel.Item>
          <img className="d-block w-100" src="/images/header02.png" alt="first slide" />
        </Carousel.Item>
        <Carousel.Item>
          <img className="d-block w-100" src="/images/header03.png" alt="first slide" />
        </Carousel.Item>
        <Carousel.Item>
          <img className="d-block w-100" src="/images/header04.png" alt="first slide" />
        </Carousel.Item>
      </Carousel>

    </>
  )
}

export default Header