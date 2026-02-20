import React, { useState } from "react";
import ProfileManager from "../components/ProfileManager";

export default function ProfilePage() {
  const [showProfile, setShowProfile] = useState(true);
  return (
    <div style={{ display: "flex", flexDirection: "column", alignItems: "center", marginTop: 40 }}>
      <h2>Profile Management</h2>
      <ProfileManager onProfileUpdate={() => {}} />
    </div>
  );
}
