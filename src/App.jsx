import { Route, Routes } from "react-router-dom";
import "bootstrap/dist/css/bootstrap.min.css";
import HomePage from "./components/pages/HomePage";
import LoginView from "./components/auth/LoginView";
import JoinView from "./components/auth/JoinView";
import GroupTalkPage from "./components/pages/GroupTalkPage";
import StompTalkPage from "./components/pages/StompTalkPage";

const App = () => {
  return (
    <>
      <div className="container">
      <Routes>
        <Route path="/" element={<HomePage />} />
        <Route path="/login" element={<LoginView />} />
        <Route path="/join" element={<JoinView />} />
        <Route path="/stomp/talk" element={<StompTalkPage />} />
        <Route path="/group/list" element={<GroupTalkPage />} />
      </Routes>
      </div>
    </>
  );
}

export default App
