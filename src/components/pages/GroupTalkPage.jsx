import React from 'react'
import TalkHeader from '../include/TalkHeader'
import Footer from '../include/Footer'

const GroupTalkPage = () => {
  return (
    <>
      <TalkHeader />

      <Footer />
    </>
  )
}

export default GroupTalkPage

/*
- 단톡방을 생성하기
- 이미 만들어진 단톡방 목록 조회
- 단톡방 이름 옆에 참여하기 버튼 클릭시 talk participant
- 하나의 메서드에서 여러개의 DML처리하기
*/