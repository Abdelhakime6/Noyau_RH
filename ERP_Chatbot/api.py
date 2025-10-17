from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from pydantic import BaseModel
from typing import Optional
import json
import ollama
from datetime import datetime
import uuid
import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

app = FastAPI(title="Simple HR Bot")

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

class ChatMessage(BaseModel):
    message: str
    session_id: Optional[str] = None

class ChatResponse(BaseModel):
    response: str
    session_id: str

sessions = {}

def load_manual():
    try:
        with open('platforme.json', 'r', encoding='utf-8') as f:
            return json.load(f)
    except:
        return {
            "faq": {
                "platform_purpose": "This HR platform manages employee lifecycle from onboarding to offboarding, including performance tracking and system access management.",
                "create_account": "Navigate to Users → Add New. Fill required fields, assign role, and send credentials."
            },
            "procedures": {
                "onboarding": "3 steps: 1) Create profile 2) Assign role 3) Setup equipment. Needs ID, Contract, Tax forms.",
                "performance_review": "Annual process with self-assessment, manager evaluation, and development planning."
            }
        }

manual = load_manual()
manual_text = json.dumps(manual, indent=2)

# System message that works (like your terminal setup)
SYSTEM_PROMPT = f"""You are an ERP HR bot. Answer questions based on this manual:

{manual_text}

Be helpful and direct. Keep responses under 3 sentences when possible."""

def get_response(message: str, session_id: str) -> str:
    """Simple direct model call"""
    
    if session_id not in sessions:
        sessions[session_id] = []
    
    sessions[session_id].append({'role': 'user', 'content': message})
    
    
    if len(sessions[session_id]) > 4:
        sessions[session_id] = sessions[session_id][-4:]
    
    try:
        messages = [{'role': 'system', 'content': SYSTEM_PROMPT}]
        messages.extend(sessions[session_id])
        
        response = ollama.chat(
            model='qwen2.5:0.5b',
            messages=messages,
            options={
                'temperature': 0.2,
                'num_predict': 100,
            }
        )
        
        bot_response = response['message']['content'].strip()
        
        sessions[session_id].append({'role': 'assistant', 'content': bot_response})
        
        return bot_response
        
    except Exception as e:
        logger.error(f"Error: {e}")
        return "I'm having trouble right now. Please try again."

@app.post("/chat", response_model=ChatResponse)
async def chat(chat_message: ChatMessage):
    session_id = chat_message.session_id or str(uuid.uuid4())
    
    response = get_response(chat_message.message, session_id)
    
    return ChatResponse(
        response=response,
        session_id=session_id
    )

@app.get("/health")
async def health():
    return {"status": "healthy", "sessions": len(sessions)}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)