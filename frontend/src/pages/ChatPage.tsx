import React, { useState } from 'react';
import { Bot, Send, Sparkles, User } from 'lucide-react';
import { chatApi } from '../api/chatApi';
import { ApiError } from '../api/httpClient';
import { useAuth } from '../context/AuthContext';
import { useNotification } from '../context/NotificationContext';

interface ChatMessageItem {
  id: string;
  sender: 'user' | 'assistant' | 'error';
  text: string;
  toolsUsed?: string[];
  timestamp: string;
}

const SUGGESTIONS = [
  'Quels sont mes bénéficiaires ?',
  'Quels sont mes virements en attente ?',
  'Quel est le montant total de mes virements exécutés ?',
];

export const ChatPage: React.FC = () => {
  const { session } = useAuth();
  const { notify } = useNotification();

  const [messages, setMessages] = useState<ChatMessageItem[]>([
    {
      id: 'welcome',
      sender: 'assistant',
      text: 'Bonjour ! Je suis votre assistant bancaire en lecture seule (MCP). Posez-moi vos questions sur vos bénéficiaires ou vos virements.',
      timestamp: new Date().toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' }),
    },
  ]);
  const [input, setInput] = useState('');
  const [sending, setSending] = useState(false);
  const [error, setError] = useState('');

  const sendQuestion = async (questionText: string) => {
    const trimmed = questionText.trim();
    if (!trimmed || sending) return;

    const now = new Date().toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' });
    const userMsg: ChatMessageItem = {
      id: `user-${Date.now()}`,
      sender: 'user',
      text: trimmed,
      timestamp: now,
    };

    setMessages((prev) => [...prev, userMsg]);
    setInput('');
    setError('');
    setSending(true);

    try {
      const response = await chatApi.sendMessage({
        message: trimmed,
        clientId: session?.clientId,
      });

      const assistantMsg: ChatMessageItem = {
        id: `bot-${Date.now()}`,
        sender: 'assistant',
        text: response.reply,
        toolsUsed: response.toolsUsed,
        timestamp: new Date().toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' }),
      };
      setMessages((prev) => [...prev, assistantMsg]);
    } catch (err) {
      const msg =
        err instanceof ApiError
          ? err.message
          : "L'assistant est momentanément indisponible.";
      setError(msg);
      notify(msg, 'error');
      setMessages((prev) => [
        ...prev,
        {
          id: `err-${Date.now()}`,
          sender: 'error',
          text: msg,
          timestamp: new Date().toLocaleTimeString('fr-FR', { hour: '2-digit', minute: '2-digit' }),
        },
      ]);
    } finally {
      setSending(false);
    }
  };

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    void sendQuestion(input);
  };

  return (
    <div className="card chat-container">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: '0.5rem', marginBottom: '1rem' }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
          <Bot size={20} color="var(--primary)" />
          <h2 style={{ margin: 0, fontSize: '1.05rem' }}>Assistant conversationnel MCP</h2>
        </div>
        <span className="badge badge-EXECUTED">Lecture seule</span>
      </div>

      {error && (
        <div className="alert alert-error" role="alert">
          {error}
        </div>
      )}

      <div className="chat-suggestions">
        {SUGGESTIONS.map((suggestion) => (
          <button
            key={suggestion}
            type="button"
            className="btn btn-outline chat-suggestion-btn"
            disabled={sending}
            onClick={() => void sendQuestion(suggestion)}
          >
            <Sparkles size={14} />
            <span>{suggestion}</span>
          </button>
        ))}
      </div>

      <div className="chat-messages" aria-label="Historique de la conversation">
        {messages.map((msg) => (
          <div key={msg.id} className={`chat-bubble chat-bubble-${msg.sender}`}>
            <div className="chat-bubble-header">
              <span style={{ display: 'inline-flex', alignItems: 'center', gap: '0.35rem', fontWeight: 600 }}>
                {msg.sender === 'user' ? <User size={14} /> : <Bot size={14} />}
                {msg.sender === 'user' ? 'Vous' : msg.sender === 'error' ? 'Erreur' : 'Assistant'}
              </span>
              <span style={{ fontSize: '0.75rem', opacity: 0.75 }}>{msg.timestamp}</span>
            </div>
            <p style={{ margin: '0.35rem 0 0', whiteSpace: 'pre-wrap' }}>{msg.text}</p>
            {msg.toolsUsed && msg.toolsUsed.length > 0 && (
              <div className="chat-tools">
                Outils MCP :{' '}
                {msg.toolsUsed.map((tool) => (
                  <code key={tool} className="chat-tool-chip">
                    {tool}
                  </code>
                ))}
              </div>
            )}
          </div>
        ))}

        {sending && (
          <div className="chat-bubble chat-bubble-assistant" role="status">
            <span>L'assistant analyse votre demande...</span>
          </div>
        )}
      </div>

      <form onSubmit={handleSubmit} className="chat-input-row">
        <input
          type="text"
          className="form-control"
          aria-label="Votre question"
          placeholder="Posez une question sur vos bénéficiaires ou virements..."
          value={input}
          onChange={(e) => setInput(e.target.value)}
          disabled={sending}
        />
        <button type="submit" className="btn btn-primary" disabled={sending || !input.trim()}>
          <Send size={16} />
          <span>Envoyer</span>
        </button>
      </form>
    </div>
  );
};
