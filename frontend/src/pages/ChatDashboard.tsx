import React, { useState, useRef, useEffect } from 'react';
import { useAuth } from '../context/AuthContext';
import { LogOut, MessageSquarePlus, UserCircle, Bot, Send, Loader2 } from 'lucide-react';
import api from '../lib/api';
import ReactMarkdown from 'react-markdown';
import remarkGfm from 'remark-gfm';

interface Session {
  id: number;
  title: string;
  createdAt: string;
}

interface Message {
  role: 'user' | 'assistant' | 'system';
  content: string;
}

export default function ChatDashboard() {
  const { user, logout } = useAuth();
  const [inputVal, setInputVal] = useState("");
  const [messages, setMessages] = useState<Message[]>([]);
  const [isLoading, setIsLoading] = useState(false);

  const [sessions, setSessions] = useState<Session[]>([]);
  const [activeSessionId, setActiveSessionId] = useState<number | null>(null);

  const isCreatingSession = useRef(false);

  const bottomRef = useRef<HTMLDivElement>(null);

  useEffect(() => {
    bottomRef.current?.scrollIntoView({ behavior: 'smooth' });
  }, [messages, isLoading]);

  // Fetch all sessions on mount
  useEffect(() => {
    loadSessions();
  }, []);

  const loadSessions = async () => {
    try {
      const res = await api.get('/chat/sessions');
      setSessions(res.data);
      if (res.data.length === 0 && !activeSessionId && !isCreatingSession.current) {
        isCreatingSession.current = true;
        // For brand new accounts, create an empty session automatically
        try {
          const newRes = await api.post('/chat/sessions');
          setSessions([newRes.data]);
          setActiveSessionId(newRes.data.id);
        } finally {
          isCreatingSession.current = false;
        }
      }
    } catch (err) {
      console.error("Failed to load sessions", err);
    }
  };

  const handleSelectSession = async (id: number) => {
    setActiveSessionId(id);
    setMessages([]);
    try {
      const res = await api.get(`/chat/sessions/${id}/messages`);
      setMessages(res.data);
    } catch (err) {
      console.error("Failed to load messages", err);
    }
  };

  const handleNewChat = async () => {
    try {
      const res = await api.post('/chat/sessions');
      const newSession = res.data;
      setSessions(prev => [newSession, ...prev]);
      setActiveSessionId(newSession.id);
      setMessages([]);
    } catch (err) {
      console.error("Failed to create new session", err);
      // Fallback
      setActiveSessionId(null);
      setMessages([]);
    }
  };

  const handleSend = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!inputVal.trim() || isLoading) return;

    const newMsgs = [...messages, { role: 'user', content: inputVal } as const];
    setMessages(newMsgs);
    setInputVal("");
    setIsLoading(true);

    try {
      const response = await api.post('/ai/chat', {
        sessionId: activeSessionId,
        content: inputVal
      });

      const newSessionId = response.data.sessionId;

      if (!activeSessionId) {
        setActiveSessionId(newSessionId);
      }

      // Update sidebar completely in background so the new title reflects
      loadSessions();

      setMessages((prev) => [
        ...prev,
        { role: 'assistant', content: response.data.reply }
      ]);
    } catch (error) {
      console.error("AI chat error:", error);
      setMessages((prev) => [
        ...prev,
        { role: 'assistant', content: "An error occurred while connecting to the AI. Please try again." }
      ]);
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="dashboard-container">
      {/* Sidebar Layout */}
      <aside className="sidebar">
        <div className="sidebar-top">
          <button className="new-chat-btn" onClick={handleNewChat}>
            <MessageSquarePlus size={20} />
            <span>New Chat</span>
          </button>

          <div className="chat-history">
            <div className="history-group">Conversations</div>
            {sessions.map(s => (
              <div
                key={s.id}
                className={`history-item ${s.id === activeSessionId ? 'active' : ''}`}
                onClick={() => handleSelectSession(s.id)}
              >
                <Bot size={18} /> {s.title}
              </div>
            ))}
          </div>
        </div>

        <div className="sidebar-bottom">

          <div className="user-profile">
            <UserCircle size={28} />
            <div className="user-info">
              <span className="user-email">{user?.email}</span>
            </div>
            <button className="logout-btn" onClick={logout} title="Logout">
              <LogOut size={20} />
            </button>
          </div>
        </div>
      </aside>

      {/* Main Chat Layout */}
      {messages.length === 0 ? (
        <main className="chat-main new-chat-layout">
          <div className="welcome-hero">
            <div className="welcome-logo-container">
              <Bot size={72} className="welcome-icon" />
            </div>
            <h1>How can I help you today?</h1>
            <p className="welcome-subtitle">Ask a question, request a summary, or start chatting.</p>
          </div>

          <div className="chat-input-area standalone">
            <form onSubmit={handleSend} className="input-form expanded-form">
              <input
                type="text"
                placeholder="Message AI assistant..."
                value={inputVal}
                onChange={(e) => setInputVal(e.target.value)}
                autoFocus
              />
              <button type="submit" disabled={!inputVal.trim() || isLoading} className="send-btn">
                {isLoading ? <Loader2 className="spinner" size={18} /> : <Send size={18} />}
              </button>
            </form>
            <div className="disclaimer">
              Powered by Groq High-Speed API. Connected securely via {user?.email}.
            </div>
          </div>
        </main>
      ) : (
        <main className="chat-main">
          <header className="chat-header">
            <h2>{activeSessionId ? sessions.find(s => s.id === activeSessionId)?.title : 'New Conversation...'}</h2>
          </header>

          <div className="chat-content">
            <div className="messages-list">
              {messages.filter(msg => msg.role !== 'system').map((msg, idx) => (
                <div key={idx} className={`message-row ${msg.role}`}>
                  <div className="message-avatar">
                    {msg.role === 'user' ? <UserCircle size={28} /> : <Bot size={28} />}
                  </div>
                  <div className="message-bubble">
                    {msg.role === 'user' ? (
                      <p>{msg.content}</p>
                    ) : (
                      <ReactMarkdown remarkPlugins={[remarkGfm]}>
                        {msg.content}
                      </ReactMarkdown>
                    )}
                  </div>
                </div>
              ))}
              {isLoading && (
                <div className="message-row assistant">
                  <div className="message-avatar">
                    <Bot size={28} />
                  </div>
                  <div className="message-bubble typing-indicator">
                    <Loader2 size={18} className="spinner" />
                  </div>
                </div>
              )}
              <div ref={bottomRef} />
            </div>
          </div>

          <div className="chat-input-area">
            <form onSubmit={handleSend} className="input-form">
              <input
                type="text"
                placeholder="Message AI assistant..."
                value={inputVal}
                onChange={(e) => setInputVal(e.target.value)}
              />
              <button type="submit" disabled={!inputVal.trim()} className="send-btn">
                <Send size={18} />
              </button>
            </form>
            <div className="disclaimer">
              Live AI Integration Active. Connected securely via {user?.email}.
            </div>
          </div>
        </main>
      )}
    </div>
  );
}
