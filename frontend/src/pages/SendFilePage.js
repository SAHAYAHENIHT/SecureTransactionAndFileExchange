import React, { useState, useEffect, useContext } from "react";
import { UserContext } from "../components/Layout";

export default function SendFilePage() {
  const { user } = useContext(UserContext);
  const [sendMode, setSendMode] = useState("upload");
  const [sendFile, setSendFile] = useState(null);
  const [selectedUploaded, setSelectedUploaded] = useState("");
  const [sendRecipient, setSendRecipient] = useState("");
  const [sendMsg, setSendMsg] = useState("");
  const [files, setFiles] = useState([]);
  const token = localStorage.getItem("jwt");

  useEffect(() => {
    if (user && user.username) {
      fetchFiles();
    }
    // eslint-disable-next-line
  }, [user]);

  const fetchFiles = async () => {
    if (!user) return;
    try {
      const res = await fetch(`http://localhost:8080/api/files/my-files?username=${user.username}`,
        { headers: { Authorization: `Bearer ${token}` } });
      if (res.ok) {
        const data = await res.json();
        setFiles(data);
      } else {
        setFiles([]);
      }
    } catch (err) {
      setFiles([]);
    }
  };

  const handleSend = async (e) => {
    e.preventDefault();
    if (!sendRecipient) {
      setSendMsg("Please enter recipient.");
      return;
    }
    if (sendMode === "upload") {
      if (!sendFile) {
        setSendMsg("Please select a file to upload and send.");
        return;
      }
      const formData = new FormData();
      formData.append("recipient", sendRecipient);
      formData.append("file", sendFile);
      try {
        const res = await fetch("http://localhost:8080/api/files/send", {
          method: "POST",
          headers: token ? { Authorization: `Bearer ${token}` } : {},
          body: formData,
        });
        const text = await res.text();
        setSendMsg(text);
      } catch (err) {
        setSendMsg("Error sending file.");
      }
    } else if (sendMode === "existing") {
      if (!selectedUploaded) {
        setSendMsg("Please select an uploaded file.");
        return;
      }
      const formData = new FormData();
      formData.append("filename", selectedUploaded);
      formData.append("recipient", sendRecipient);
      try {
        const res = await fetch("http://localhost:8080/api/files/send-uploaded", {
          method: "POST",
          headers: token ? { Authorization: `Bearer ${token}` } : {},
          body: formData,
        });
        const text = await res.text();
        setSendMsg(text);
      } catch (err) {
        setSendMsg("Error sending uploaded file.");
      }
    }
  };

  return (
    <div style={{ maxWidth: 600, margin: "40px auto", background: "#f1f3f6", padding: 32, borderRadius: 12, boxShadow: "0 2px 8px #eee" }}>
      <h2>Send File</h2>
      <form onSubmit={handleSend}>
        <div style={{ marginBottom: 10 }}>
          <label>
            <input
              type="radio"
              name="sendMode"
              value="upload"
              checked={sendMode === "upload"}
              onChange={() => { setSendMode("upload"); setSendMsg(""); }}
            />
            Upload New File
          </label>
          <label style={{ marginLeft: 16 }}>
            <input
              type="radio"
              name="sendMode"
              value="existing"
              checked={sendMode === "existing"}
              onChange={() => { setSendMode("existing"); setSendMsg(""); }}
            />
            Send Uploaded File
          </label>
        </div>
        {sendMode === "upload" && (
          <input type="file" onChange={e => setSendFile(e.target.files[0])} required />
        )}
        {sendMode === "existing" && (
          <select value={selectedUploaded} onChange={e => setSelectedUploaded(e.target.value)} required>
            <option value="">--Select File--</option>
            {files.map(file => (
              <option key={file.id || file.filename} value={file.filename}>{file.originalFilename || file.filename}</option>
            ))}
          </select>
        )}
        <input
          type="text"
          placeholder="Recipient Username"
          value={sendRecipient}
          onChange={e => setSendRecipient(e.target.value)}
          required
          style={{ marginLeft: 10 }}
        />
        <button type="submit" style={{ marginLeft: 10 }}>Send File</button>
      </form>
      {sendMsg && <div style={{ marginTop: 12 }}>{sendMsg}</div>}
    </div>
  );
}
