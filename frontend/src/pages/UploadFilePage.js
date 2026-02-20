import React, { useState } from "react";

export default function UploadFilePage() {
  const [uploadFile, setUploadFile] = useState(null);
  const [uploadMsg, setUploadMsg] = useState("");
  const token = localStorage.getItem("jwt");

  const handleUpload = async (e) => {
    e.preventDefault();
    if (!uploadFile) return;
    const formData = new FormData();
    formData.append("file", uploadFile);
    const username = localStorage.getItem("username");
    if (username) formData.append("owner", username);
    try {
      const res = await fetch("http://localhost:8080/api/files/upload", {
        method: "POST",
        headers: token ? { Authorization: `Bearer ${token}` } : {},
        body: formData,
      });
      const text = await res.text();
      setUploadMsg(text);
    } catch (err) {
      setUploadMsg("Upload failed");
    }
  };

  return (
    <div style={{ maxWidth: 500, margin: "40px auto", background: "#f8f9fa", padding: 32, borderRadius: 12, boxShadow: "0 2px 8px #eee" }}>
      <h2>Upload File</h2>
      <form onSubmit={handleUpload}>
        <input type="file" onChange={e => setUploadFile(e.target.files[0])} required />
        <button type="submit" style={{ marginLeft: 10 }}>Upload</button>
      </form>
      {uploadMsg && <div style={{ marginTop: 12 }}>{uploadMsg}</div>}
    </div>
  );
}
