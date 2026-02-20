import React, { useEffect, useState, useContext } from 'react';
// Add request status state
import { UserContext } from './Layout';
import * as XLSX from 'xlsx';

function FileManager() {
  const { user } = useContext(UserContext);
  const [requestStatus, setRequestStatus] = useState({});
  // Filter states
  const [filterUsername, setFilterUsername] = useState("");
  const [filterFileName, setFilterFileName] = useState("");
    // Handle download request for recipients
    const handleRequestDownload = async (filename) => {
      const token = localStorage.getItem('jwt');
      try {
        const res = await fetch('http://localhost:8080/api/files/request-download', {
          method: 'POST',
          headers: { 'Content-Type': 'application/x-www-form-urlencoded', Authorization: `Bearer ${token}` },
          body: `filename=${encodeURIComponent(filename)}`
        });
        const text = await res.text();
        setRequestStatus(prev => ({ ...prev, [filename]: text }));
      } catch {
        setRequestStatus(prev => ({ ...prev, [filename]: 'Request failed' }));
      }
    };
  const [files, setFiles] = useState([]);
  // Filtered files (computed)
  const filteredFiles = files.filter(file => {
    const usernameMatch = filterUsername === "" || (file.owner && file.owner.toLowerCase().includes(filterUsername.toLowerCase()));
    const fileNameMatch = filterFileName === "" || (file.originalFilename && file.originalFilename.toLowerCase().includes(filterFileName.toLowerCase())) || (file.filename && file.filename.toLowerCase().includes(filterFileName.toLowerCase()));
    return usernameMatch && fileNameMatch;
  });
  const [uploadFile, setUploadFile] = useState(null);
  const [uploadMsg, setUploadMsg] = useState('');
  const [sendMode, setSendMode] = useState('upload'); // 'upload' or 'existing'
  const [sendFile, setSendFile] = useState(null);
  const [selectedUploaded, setSelectedUploaded] = useState('');
  const [sendRecipient, setSendRecipient] = useState('');
  const [sendMsg, setSendMsg] = useState('');
  const [fetchMsg, setFetchMsg] = useState('');
  const [sharedWithMe, setSharedWithMe] = useState([]);
  const [sharedByMe, setSharedByMe] = useState([]);
  const [sharedWithMeMsg, setSharedWithMeMsg] = useState('');
  const [sharedByMeMsg, setSharedByMeMsg] = useState('');
  


  useEffect(() => {
    if (user && user.username) {
      fetchFiles();
      fetchSharedWithMe();
      fetchSharedByMe();
    }
    // eslint-disable-next-line
  }, [user]);
  // Fetch files shared with the user
  const fetchSharedWithMe = async () => {
    if (!user) return;
    const token = localStorage.getItem('jwt');
    try {
      const res = await fetch(`http://localhost:8080/api/files/shared-with-me?username=${user.username}`,
        { headers: { Authorization: `Bearer ${token}` } });
      if (res.ok) {
        const data = await res.json();
        setSharedWithMe(data);
        setSharedWithMeMsg('');
      } else {
        setSharedWithMe([]);
        setSharedWithMeMsg('Failed to fetch shared files');
      }
    } catch (err) {
      setSharedWithMe([]);
      setSharedWithMeMsg('Failed to fetch shared files');
    }
  };

  // Fetch files the user has shared with others
  const fetchSharedByMe = async () => {
    if (!user) return;
    const token = localStorage.getItem('jwt');
    try {
      const res = await fetch(`http://localhost:8080/api/files/shared-by-me?username=${user.username}`,
        { headers: { Authorization: `Bearer ${token}` } });
      if (res.ok) {
        const data = await res.json();
        setSharedByMe(data);
        setSharedByMeMsg('');
      } else {
        setSharedByMe([]);
        setSharedByMeMsg('Failed to fetch shared files');
      }
    } catch (err) {
      setSharedByMe([]);
      setSharedByMeMsg('Failed to fetch shared files');
    }
  };

  const fetchFiles = async () => {
    if (!user) return;
    const token = localStorage.getItem('jwt');
    try {
      const res = await fetch(`http://localhost:8080/api/files/my-files?username=${user.username}`,
        { headers: { Authorization: `Bearer ${token}` } });
      if (res.ok) {
        const data = await res.json();
        setFiles(data);
        setFetchMsg('');
      } else {
        setFiles([]);
        setFetchMsg('Failed to fetch files');
      }
    } catch (err) {
      setFiles([]);
      setFetchMsg('Failed to fetch files');
    }
  };

  const handleUpload = async (e) => {
    e.preventDefault();
    if (!uploadFile) return;
    const formData = new FormData();
    formData.append('file', uploadFile);
    if (user?.username) formData.append('owner', user.username);
    const token = localStorage.getItem('jwt');
    try {
      const res = await fetch('http://localhost:8080/api/files/upload', {
        method: 'POST',
        headers: token ? { Authorization: `Bearer ${token}` } : {},
        body: formData
      });
      const text = await res.text();
      setUploadMsg(text);
      fetchFiles();
    } catch (err) {
      setUploadMsg('Upload failed');
    }
  };

  // Download for owner (My Files)
  const handleDownload = async (filename, originalFilename) => {
    const token = localStorage.getItem('jwt');
    try {
      const res = await fetch(`http://localhost:8080/api/files/download-owner?filename=${encodeURIComponent(filename)}`, {
        headers: token ? { Authorization: `Bearer ${token}` } : {},
      });
      if (!res.ok) throw new Error('Download failed');
      const blob = await res.blob();
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = originalFilename || filename;
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    } catch (err) {
      setFetchMsg('Download failed');
    }
  };

  // Download for shared-with-me (token-based, single-use)
  const handleDownloadShared = async (filename) => {
    const token = localStorage.getItem('jwt');
    try {
      // Request a share token
      const resToken = await fetch(`http://localhost:8080/api/files/generate-share-token?filename=${encodeURIComponent(filename)}&recipient=${user.username}`, {
        method: 'POST',
        headers: token ? { Authorization: `Bearer ${token}` } : {},
      });
      if (!resToken.ok) throw new Error('Failed to get download token');
      const { token: shareToken } = await resToken.json();
      // Use the token to download
      const res = await fetch(`http://localhost:8080/api/files/download-with-token?token=${encodeURIComponent(shareToken)}`);
      if (!res.ok) throw new Error('Download failed');
      const blob = await res.blob();
      const url = window.URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      document.body.appendChild(a);
      a.click();
      a.remove();
      window.URL.revokeObjectURL(url);
    } catch (err) {
      setSharedWithMeMsg('Download failed or token expired');
    }
  };

  // View file inline (PDF, etc.)
  
  const [excelData, setExcelData] = useState(null);
  const [showExcelModal, setShowExcelModal] = useState(false);

  const handleView = async (filename, originalFilename) => {
    const token = localStorage.getItem('jwt');
    const isExcel = originalFilename?.endsWith('.xlsx') || originalFilename?.endsWith('.xls');
    const isCSV = originalFilename?.endsWith('.csv');
    try {
      const res = await fetch(`http://localhost:8080/api/files/view/${encodeURIComponent(filename)}`, {
        headers: token ? { Authorization: `Bearer ${token}` } : {},
      });
      if (!res.ok) throw new Error('View failed');
      const blob = await res.blob();
      if (isExcel) {
        const reader = new FileReader();
        reader.onload = (e) => {
          const data = new Uint8Array(e.target.result);
          const workbook = XLSX.read(data, { type: 'array' });
          const sheetName = workbook.SheetNames[0];
          const worksheet = workbook.Sheets[sheetName];
          const jsonData = XLSX.utils.sheet_to_json(worksheet, { header: 1 });
          setExcelData(jsonData);
          setShowExcelModal(true);
        };
        reader.readAsArrayBuffer(blob);
      } else if (isCSV) {
        const reader = new FileReader();
        reader.onload = (e) => {
          const csvText = e.target.result;
          const workbook = XLSX.read(csvText, { type: 'string' });
          const sheetName = workbook.SheetNames[0];
          const worksheet = workbook.Sheets[sheetName];
          const jsonData = XLSX.utils.sheet_to_json(worksheet, { header: 1 });
          setExcelData(jsonData);
          setShowExcelModal(true);
        };
        reader.readAsText(blob);
      } else {
        const url = window.URL.createObjectURL(blob);
        window.open(url, '_blank');
        setTimeout(() => window.URL.revokeObjectURL(url), 60 * 1000);
      }
    } catch (err) {
      setFetchMsg('View failed');
    }
  };

  const handleSend = async (e) => {
    e.preventDefault();
    const token = localStorage.getItem('jwt');
    if (!sendRecipient) {
      setSendMsg('Please enter recipient.');
      return;
    }
    if (sendMode === 'upload') {
      if (!sendFile) {
        setSendMsg('Please select a file to upload and send.');
        return;
      }
      const formData = new FormData();
      formData.append('recipient', sendRecipient);
      formData.append('file', sendFile);
      try {
        const res = await fetch('http://localhost:8080/api/files/send', {
          method: 'POST',
          headers: token ? { Authorization: `Bearer ${token}` } : {},
          body: formData
        });
        const text = await res.text();
        setSendMsg(text);
      } catch (err) {
        setSendMsg('Error sending file.');
      }
    } else if (sendMode === 'existing') {
      if (!selectedUploaded) {
        setSendMsg('Please select an uploaded file.');
        return;
      }
      const formData = new FormData();
      formData.append('filename', selectedUploaded);
      formData.append('recipient', sendRecipient);
      try {
        const res = await fetch('http://localhost:8080/api/files/send-uploaded', {
          method: 'POST',
          headers: token ? { Authorization: `Bearer ${token}` } : {},
          body: formData
        });
        const text = await res.text();
        setSendMsg(text);
      } catch (err) {
        setSendMsg('Error sending uploaded file.');
      }
    }
  };

  return (
    <div>
      <h2>File Manager</h2>
      <section>
        <h3>My Files</h3>
        {/* Filter Section */}
      <section style={{ marginBottom: 20, background: '#f9f9f9', padding: 12, borderRadius: 8 }}>
        <h4>Filter Files</h4>
        <input
          type="text"
          placeholder="Filter by Username"
          value={filterUsername}
          onChange={e => setFilterUsername(e.target.value)}
          style={{ marginRight: 12, padding: 4 }}
        />
        <input
          type="text"
          placeholder="Filter by File Name"
          value={filterFileName}
          onChange={e => setFilterFileName(e.target.value)}
          style={{ padding: 4 }}
        />
      </section>
        <button onClick={fetchFiles} disabled={!user}>Refresh My Files</button>
        {fetchMsg && <div>{fetchMsg}</div>}
        <table style={{ width: '100%', borderCollapse: 'separate', borderSpacing: 0, marginTop: 12, background: '#fff', boxShadow: '0 2px 8px #eee', borderRadius: 8, overflow: 'hidden' }}>
          <thead style={{ background: '#f5f5f5' }}>
            <tr>
              <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Filename</th>
              <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Owner</th>
              <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Uploaded</th>
              <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Action</th>
            </tr>
          </thead>
          <tbody>
            {filteredFiles.map(file => (
              <tr key={file.id || file.filename} style={{ borderBottom: '1px solid #f0f0f0' }}>
                <td style={{ padding: 10 }}>{file.originalFilename || file.filename}</td>
                <td style={{ padding: 10 }}>{file.owner || ''}</td>
                <td style={{ padding: 10 }}>{file.uploaded ? new Date(file.uploaded).toLocaleString() : (file.uploadDate ? new Date(file.uploadDate).toLocaleString() : '')}</td>
                <td style={{ padding: 10 }}>
                  <button
                    style={{
                      background: '#007bff',
                      color: '#fff',
                      border: 'none',
                      borderRadius: 4,
                      padding: '4px 12px',
                      cursor: 'pointer',
                      fontWeight: 500,
                      marginRight: 8,
                      boxShadow: '0 1px 2px #e0e0e0',
                      transition: 'background 0.2s',
                    }}
                    onClick={() => handleDownload(file.filename, file.originalFilename || file.filename)}
                  >
                    Download
                  </button>
                  <button
                    style={{
                      background: '#28a745',
                      color: '#fff',
                      border: 'none',
                      borderRadius: 4,
                      padding: '4px 12px',
                      cursor: 'pointer',
                      fontWeight: 500,
                      boxShadow: '0 1px 2px #e0e0e0',
                      transition: 'background 0.2s',
                    }}
                    onClick={() => handleView(file.filename, file.originalFilename || file.filename)}
                  >
                    View
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      <section>
        <h3>Files Shared <u>With</u> Me</h3>
        <button onClick={fetchSharedWithMe} disabled={!user}>Refresh Shared With Me</button>
        {sharedWithMeMsg && <div>{sharedWithMeMsg}</div>}
        <table style={{ width: '100%', borderCollapse: 'separate', borderSpacing: 0, marginTop: 12, background: '#fff', boxShadow: '0 2px 8px #eee', borderRadius: 8, overflow: 'hidden' }}>
          <thead style={{ background: '#f5f5f5' }}>
            <tr>
              <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Filename</th>
              <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Shared By</th>
              <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Shared At</th>
              <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Action</th>
            </tr>
          </thead>
          <tbody>
            {sharedWithMe.map(file => (
              <tr key={file.id || file.filename} style={{ borderBottom: '1px solid #f0f0f0' }}>
                <td style={{ padding: 10 }}>{file.originalFilename || file.filename}</td>
                <td style={{ padding: 10 }}>{file.sharedBy || file.owner || ''}</td>
                <td style={{ padding: 10 }}>{file.sharedAt ? new Date(file.sharedAt).toLocaleString() : ''}</td>
                <td style={{ padding: 10 }}>
                  <button
                    style={{
                      background: '#007bff',
                      color: '#fff',
                      border: 'none',
                      borderRadius: 4,
                      padding: '4px 12px',
                      cursor: 'pointer',
                      fontWeight: 500,
                      marginRight: 8,
                      boxShadow: '0 1px 2px #e0e0e0',
                      transition: 'background 0.2s',
                    }}
                    onClick={() => handleView(file.filename, file.originalFilename || file.filename)}
                  >
                    View
                  </button>
                  <button
                    style={{
                      background: '#28a745',
                      color: '#fff',
                      border: 'none',
                      borderRadius: 4,
                      padding: '4px 12px',
                      cursor: 'pointer',
                      fontWeight: 500,
                      boxShadow: '0 1px 2px #e0e0e0',
                      transition: 'background 0.2s',
                    }}
                    onClick={() => handleRequestDownload(file.filename)}
                  >
                    Request Download
                  </button>
                  {requestStatus[file.filename] && <div style={{ color: '#888', fontSize: 12, marginTop: 4 }}>{requestStatus[file.filename]}</div>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>

      {/* Excel Modal */}
      {showExcelModal && excelData && (
        <div style={{
          position: 'fixed',
          top: 0,
          left: 0,
          width: '100vw',
          height: '100vh',
          background: 'rgba(0,0,0,0.5)',
          display: 'flex',
          alignItems: 'center',
          justifyContent: 'center',
          zIndex: 9999,
        }}>
          <div style={{ background: '#fff', padding: 24, borderRadius: 8, maxHeight: '80vh', overflow: 'auto', minWidth: 400 }}>
            <h3>Excel File Preview</h3>
            <button style={{ float: 'right', marginBottom: 12 }} onClick={() => setShowExcelModal(false)}>Close</button>
            <table style={{ width: '100%', borderCollapse: 'collapse', marginTop: 16 }}>
              <tbody>
                {excelData.map((row, i) => (
                  <tr key={i}>
                    {row.map((cell, j) => (
                      <td key={j} style={{ border: '1px solid #eee', padding: 6 }}>{cell}</td>
                    ))}
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      <section>
        <h3>Files I <u>Shared</u> With Others</h3>
        <button onClick={fetchSharedByMe} disabled={!user}>Refresh Shared By Me</button>
        {sharedByMeMsg && <div>{sharedByMeMsg}</div>}
        <table style={{ width: '100%', borderCollapse: 'separate', borderSpacing: 0, marginTop: 12, background: '#fff', boxShadow: '0 2px 8px #eee', borderRadius: 8, overflow: 'hidden' }}>
          <thead style={{ background: '#f5f5f5' }}>
            <tr>
              <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Filename</th>
              <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Shared With</th>
              <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Shared At</th>
              <th style={{ padding: 10, borderBottom: '2px solid #eee', textAlign: 'left' }}>Action</th>
            </tr>
          </thead>
          <tbody>
            {sharedByMe.map(file => (
              <tr key={file.id || file.filename} style={{ borderBottom: '1px solid #f0f0f0' }}>
                <td style={{ padding: 10 }}>{file.originalFilename || file.filename}</td>
                <td style={{ padding: 10 }}>{file.sharedWith || file.recipient || ''}</td>
                <td style={{ padding: 10 }}>{file.sharedAt ? new Date(file.sharedAt).toLocaleString() : ''}</td>
                <td style={{ padding: 10 }}>
                  <button
                    style={{
                      background: '#007bff',
                      color: '#fff',
                      border: 'none',
                      borderRadius: 4,
                      padding: '4px 12px',
                      cursor: 'pointer',
                      fontWeight: 500,
                      boxShadow: '0 1px 2px #e0e0e0',
                      transition: 'background 0.2s',
                    }}
                    onClick={() => handleDownload(file.filename, file.originalFilename || file.filename)}
                  >
                    Download
                  </button>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </section>
    </div>
  );
}

export default FileManager;
