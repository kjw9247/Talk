import { Route, Routes } from "react-router-dom";
import "bootstrap/dist/css/bootstrap.min.css";
import HomePage from "./components/pages/HomePage";
import LoginView from "./components/auth/LoginView";
import JoinView from "./components/auth/JoinView";
import MemberList from "./components/talk/MemberList";
import Error403 from "./components/error/Error403";
import StompTalkPage from "./components/talk/StompTalkPage";
import GroupTalkPage from "./components/talk/GroupTalkPage";
import MyTalkPage from "./components/talk/MyTalkPage";
import NaverRedirect from "./components/auth/NaverRedirect";

const App = () => {
  return (
    <>
      <div className="container">
        <Routes>
          <Route path="/" element={<HomePage />} />
          <Route path="/login" element={<LoginView />} />
          <Route path="/oauth/naver/redirect" element={<NaverRedirect />} />
          <Route path="/join" element={<JoinView />} />
          <Route path="/member" element={<MemberList />} />
          <Route path="/403" element={<Error403 />} />
          <Route path="/stomp/talk/:roomId" element={<StompTalkPage />} />
          <Route path="/mytalk" element={<MyTalkPage />} />
          <Route path="/group/list" element={<GroupTalkPage />} />
        </Routes>
      </div>
    </>
  );
}
export default App