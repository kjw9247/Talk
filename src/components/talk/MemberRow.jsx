import React from 'react'
import { Link } from 'react-router-dom'

const MemberRow = ({member}) => {
  const handleTalk = () => {

  }
  return (
    <>
      <tr>
        <td>{member.id}</td>
        <td>
          <Link to={"/memberDetail/"+member.id}>{member.name}</Link>
        </td>
        <td>{member.email}</td>
        <td>
          <button className="btn btn-primary w-30" type='button' onClick={handleTalk}>톡하기</button>
        </td>
      </tr>
    </>
  )
}

export default MemberRow