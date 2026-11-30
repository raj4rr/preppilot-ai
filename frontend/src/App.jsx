import { useCallback, useEffect, useMemo, useState } from 'react'
import ReactMarkdown from 'react-markdown'
import remarkGfm from 'remark-gfm'
import { api } from './api'

const modules = [
  { id: 'IELTS', label: 'IELTS', sub: 'English proficiency', icon: '✦' },
  { id: 'UPSC', label: 'UPSC', sub: 'Civil services', icon: '◈' },
]

const navItems = [
  { id: 'dashboard', label: 'Overview', icon: '▦' },
  { id: 'lessons', label: 'AI lessons', icon: '▤' },
  { id: 'tests', label: 'Mock exams', icon: '◉' },
  { id: 'coach', label: 'Writing coach', icon: '✎' },
  { id: 'tutor', label: 'AI tutor', icon: '✧' },
  { id: 'library', label: 'Study library', icon: '▣' },
]

function App() {
  const [examType, setExamType] = useState('IELTS')
  const [page, setPage] = useState('dashboard')
  const [stats, setStats] = useState({ tutorials: 0, mockTests: 0, attempts: 0 })
  const [tutorials, setTutorials] = useState([])
  const [tests, setTests] = useState([])
  const [system, setSystem] = useState(null)
  const [notice, setNotice] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  const refresh = useCallback(async () => {
    try {
      const [dash, lessonList, testList, config] = await Promise.all([
        api.dashboard(examType), api.tutorials(examType), api.tests(examType), api.system(),
      ])
      setStats(dash)
      setTutorials(lessonList)
      setTests(testList)
      setSystem(config)
      setError('')
    } catch (err) { setError(err.message) }
  }, [examType])

  useEffect(() => { refresh() }, [refresh])
  useEffect(() => {
    if (!notice) return
    const timer = setTimeout(() => setNotice(''), 4200)
    return () => clearTimeout(timer)
  }, [notice])

  const changeExam = (next) => { setExamType(next); setPage('dashboard') }
  const common = { examType, loading, setLoading, setError, setNotice, refresh, tutorials, tests }

  return (
    <div className="app-shell">
      <aside className="sidebar">
        <div className="brand-lockup">
          <div className="brand-mark">P<span>✦</span></div>
          <div><div className="brand-name">PrepPilot<span>AI</span></div><div className="brand-caption">YOUR STUDY COMPANION</div></div>
        </div>
        <div className="sidebar-section-label">WORKSPACE</div>
        <nav className="side-nav">
          {navItems.map(item => (
            <button key={item.id} className={`nav-item ${page === item.id ? 'active' : ''}`} onClick={() => { setPage(item.id); setError('') }}>
              <span className="nav-icon">{item.icon}</span><span>{item.label}</span>{page === item.id && <i />}
            </button>
          ))}
        </nav>
        <div className="sidebar-bottom">
          <div className="local-ai-card">
            <div className="ai-orb">✧</div>
            <div><strong>Private AI workspace</strong><p>Powered by your local Ollama model.</p></div>
            <span className="online-dot" />
          </div>
          <div className="profile-row"><div className="avatar">S</div><div><strong>Student workspace</strong><small>Free learning account</small></div><span className="more-dot">•••</span></div>
        </div>
      </aside>

      <main className="main-area">
        <header className="topbar">
          <div className="breadcrumbs"><span>Workspace</span><b>/</b><strong>{navItems.find(x => x.id === page)?.label || 'Overview'}</strong></div>
          <div className="topbar-right">
            <div className="module-switch" aria-label="Select exam">
              {modules.map(m => <button key={m.id} onClick={() => changeExam(m.id)} className={examType === m.id ? 'selected' : ''}><span>{m.icon}</span>{m.label}</button>)}
            </div>
            <div className="top-avatar">S</div>
          </div>
        </header>

        <div className="content-wrap">
          {notice && <div className="toast success-toast">✓ {notice}</div>}
          {error && <div className="toast error-toast">! {error}<button onClick={() => setError('')}>×</button></div>}
          {page === 'dashboard' && <Dashboard examType={examType} stats={stats} tutorials={tutorials} tests={tests} system={system} setPage={setPage} />}
          {page === 'lessons' && <Lessons {...common} />}
          {page === 'tests' && <MockExams {...common} />}
          {page === 'coach' && <WritingCoach {...common} />}
          {page === 'tutor' && <Tutor {...common} />}
          {page === 'library' && <Library {...common} />}
          <footer className="footer"><span>© 2026 PrepPilot AI</span><span>Learn smarter. Prepare with purpose.</span><span className="footer-ai">✧ Local AI powered</span></footer>
        </div>
      </main>
    </div>
  )
}

function Dashboard({ examType, stats, tutorials, tests, system, setPage }) {
  const isIelts = examType === 'IELTS'
  return (
    <>
      <section className="hero-banner">
        <div className="hero-copy">
          <div className="eyebrow"><span className="eyebrow-line" /> YOUR PERSONAL AI STUDY SPACE</div>
          <h1>Your next goal,<br /><em>in focus.</em></h1>
          <p>{isIelts ? 'Build the skills and confidence to reach your target IELTS band, one focused session at a time.' : 'Turn a vast syllabus into a clear, consistent preparation plan for the Civil Services Examination.'}</p>
          <div className="hero-actions"><button className="btn-primary" onClick={() => setPage('lessons')}>Create a lesson <span>↗</span></button><button className="btn-ghost" onClick={() => setPage('tests')}>Explore mock tests</button></div>
        </div>
        <div className="hero-art" aria-hidden="true"><div className="orbit orbit-one"/><div className="orbit orbit-two"/><div className="hero-glow"/><div className="book-stack"><div className="book book-back"/><div className="book book-mid"/><div className="book book-front"><span>STUDY<br/>SMARTER</span><i>✦</i></div></div><div className="floating-chip chip-score">✧ &nbsp; Daily focus</div><div className="floating-chip chip-progress"><span className="progress-ring">↗</span><span><b>Keep going</b><small>Progress starts here</small></span></div></div>
        <div className="hero-footer"><span>01 / YOUR LEARNING JOURNEY</span><span>AI-GUIDED PREPARATION</span></div>
      </section>

      <div className="section-heading"><div><div className="eyebrow dark-eyebrow">YOUR ACTIVITY</div><h2>Preparation at a glance</h2></div><span className="muted-label">{examType} workspace</span></div>
      <div className="stats-grid">
        <StatCard icon="▤" label="AI lessons created" value={stats.tutorials} tone="violet" note="Your saved learning notes" />
        <StatCard icon="◉" label="Mock tests ready" value={stats.mockTests} tone="blue" note="Practice sets in your library" />
        <StatCard icon="↗" label="Test attempts" value={stats.attempts} tone="amber" note="Every attempt builds progress" />
      </div>

      <div className="dashboard-columns">
        <section className="panel recent-panel">
          <div className="panel-heading"><div><div className="eyebrow dark-eyebrow">PICK UP WHERE YOU LEFT OFF</div><h3>Recent learning</h3></div><button className="text-action" onClick={() => setPage('lessons')}>All lessons ↗</button></div>
          {tutorials.length ? tutorials.slice(0, 3).map((lesson, i) => <div className="recent-row" key={lesson.id}><div className={`recent-icon icon-${i % 3}`}>▤</div><div className="recent-main"><strong>{lesson.title}</strong><small>{lesson.level} · {new Date(lesson.createdAt).toLocaleDateString()}</small></div><span className="status-pill">Ready</span></div>) : <EmptyInline title="No lessons yet" text="Generate your first AI-powered topic lesson." action="Create lesson" onClick={() => setPage('lessons')} />}
        </section>
        <section className="panel quick-panel">
          <div className="eyebrow dark-eyebrow">QUICK START</div><h3>Make today count.</h3><p>Choose a focused activity to move your preparation forward.</p>
          <button className="quick-action" onClick={() => setPage('tests')}><span className="quick-icon purple">◉</span><span><b>Take a mock test</b><small>Check what you know</small></span><i>→</i></button>
          <button className="quick-action" onClick={() => setPage('tutor')}><span className="quick-icon mint">✧</span><span><b>Ask your AI tutor</b><small>Get a concept explained</small></span><i>→</i></button>
          <div className="system-note"><span className="pulse"/> Model: {system?.chatModel || 'Ollama local'} <small>· local inference</small></div>
        </section>
      </div>
      <div className="bottom-note"><span className="note-spark">✦</span><div><b>A smarter way to prepare</b><p>Generate structured learning material, practise with questions and understand where to improve.</p></div><button onClick={() => setPage('library')}>Build your study library ↗</button></div>
      {tests.length > 0 && <div className="subtle-footnote">You have {tests.length} saved mock test{tests.length === 1 ? '' : 's'} ready to practise.</div>}
    </>
  )
}

function StatCard({ icon, label, value, tone, note }) {
  return <div className="stat-card"><div className={`stat-icon ${tone}`}>{icon}</div><div className="stat-label">{label}</div><div className="stat-value">{value}</div><div className="stat-note">{note}</div></div>
}

function EmptyInline({ title, text, action, onClick }) {
  return <div className="empty-inline"><div className="empty-symbol">✧</div><div><b>{title}</b><p>{text}</p></div>{action && <button onClick={onClick}>{action} →</button>}</div>
}

function PageIntro({ eyebrow, title, description, action }) {
  return <div className="page-intro"><div><div className="eyebrow dark-eyebrow">{eyebrow}</div><h1>{title}</h1><p>{description}</p></div>{action}</div>
}

function Lessons({ examType, loading, setLoading, setError, setNotice, refresh, tutorials }) {
  const [topic, setTopic] = useState(examType === 'IELTS' ? 'IELTS Writing Task 2: opinion essays' : 'Fundamental Rights');
  const [level, setLevel] = useState(examType === 'IELTS' ? 'Band 6 to 7' : 'Foundation');
  const [language, setLanguage] = useState('English')
  const [active, setActive] = useState(null)
  useEffect(() => { setTopic(examType === 'IELTS' ? 'IELTS Writing Task 2: opinion essays' : 'Fundamental Rights'); setLevel(examType === 'IELTS' ? 'Band 6 to 7' : 'Foundation'); setActive(null) }, [examType])
  async function generate(e) {
    e.preventDefault(); setLoading(true); setError('')
    try { const saved = await api.tutorial({ examType, topic, level, language }); setActive(saved); await refresh(); setNotice('Your lesson is ready and saved.') }
    catch (err) { setError(err.message) } finally { setLoading(false) }
  }
  return <>
    <PageIntro eyebrow="LEARN SOMETHING NEW" title="AI lesson studio" description="Turn any topic into a structured, easy-to-follow study lesson." />
    <div className="studio-grid">
      <form className="panel form-panel" onSubmit={generate}>
        <div className="form-title"><span className="form-symbol">✧</span><div><h3>Create a new lesson</h3><p>Choose a topic and let PrepPilot build your study guide.</p></div></div>
        <label>Exam module</label><div className="static-select">{examType === 'IELTS' ? 'IELTS preparation' : 'UPSC Civil Services'}<span>✓</span></div>
        <label htmlFor="lesson-topic">Topic or skill</label><input id="lesson-topic" value={topic} onChange={e => setTopic(e.target.value)} placeholder="e.g. IELTS speaking part 2" required />
        <label htmlFor="lesson-level">Learning level</label><select id="lesson-level" value={level} onChange={e => setLevel(e.target.value)}>{(examType === 'IELTS' ? ['Beginner', 'Band 5 to 6', 'Band 6 to 7', 'Band 7 to 8', 'Advanced'] : ['Foundation', 'Prelims', 'Mains', 'Advanced']).map(x => <option key={x}>{x}</option>)}</select>
        <label htmlFor="lesson-language">Explanation language</label><select id="lesson-language" value={language} onChange={e => setLanguage(e.target.value)}><option>English</option><option>Hindi</option><option>English + Hindi</option></select>
        <button className="btn-primary full-btn" disabled={loading || !topic.trim()}>{loading ? <><span className="spinner"/> Creating lesson...</> : <>Generate lesson <span>✦</span></>}</button>
        <small className="form-footnote">AI output is a study aid. Review important exam facts against trusted sources.</small>
      </form>
      <section className="panel lesson-preview">
        {active ? <><div className="preview-top"><span className="status-pill">{active.generationSource === 'OLLAMA' ? 'Generated by Ollama' : 'Starter lesson'}</span><span className="muted-label">{active.level}</span></div><h2>{active.title}</h2><div className="markdown-body"><ReactMarkdown remarkPlugins={[remarkGfm]}>{active.content}</ReactMarkdown></div></> : <div className="preview-empty"><div className="preview-illustration"><div className="paper-shape"><span/><span/><span/><i>✦</i></div></div><div className="eyebrow dark-eyebrow">YOUR LESSON PREVIEW</div><h3>Your next lesson starts here.</h3><p>Generate a topic-specific guide with learning objectives, explanations, examples and self-check questions.</p></div>}
      </section>
    </div>
    <div className="section-heading compact-heading"><div><div className="eyebrow dark-eyebrow">YOUR LIBRARY</div><h2>Recently created lessons</h2></div><span className="muted-label">{tutorials.length} saved</span></div>
    <div className="lesson-list">{tutorials.length ? tutorials.map(item => <button className="lesson-list-row" key={item.id} onClick={() => setActive(item)}><div className="recent-icon icon-0">▤</div><div><b>{item.title}</b><small>{item.level} · {new Date(item.createdAt).toLocaleString()}</small></div><span className="source-tag">{item.generationSource === 'OLLAMA' ? 'OLLAMA' : 'STARTER'}</span><span className="row-arrow">↗</span></button>) : <div className="panel muted-empty">Your saved lessons will appear here.</div>}</div>
  </>
}

function MockExams({ examType, loading, setLoading, setError, setNotice, refresh, tests }) {
  const [topic, setTopic] = useState(examType === 'IELTS' ? 'Grammar and vocabulary' : 'Indian Polity');
  const [difficulty, setDifficulty] = useState('Intermediate')
  const [count, setCount] = useState(10)
  const [duration, setDuration] = useState(20)
  const [activeTest, setActiveTest] = useState(null)
  const [answers, setAnswers] = useState({})
  const [result, setResult] = useState(null)
  useEffect(() => { setTopic(examType === 'IELTS' ? 'Grammar and vocabulary' : 'Indian Polity'); setActiveTest(null); setResult(null); setAnswers({}) }, [examType])
  async function createTest(e) {
    e.preventDefault(); setLoading(true); setError('')
    try { await api.generateTest({ examType, topic, difficulty, numberOfQuestions: Number(count), durationMinutes: Number(duration) }); await refresh(); setNotice('Mock test created. It is ready in your test library.') }
    catch (err) { setError(err.message) } finally { setLoading(false) }
  }
  async function openTest(id) {
    setError(''); setResult(null); setAnswers({})
    try { const data = await api.test(id); setActiveTest(data) } catch (err) { setError(err.message) }
  }
  async function submit(e) {
    e.preventDefault(); setLoading(true); setError('')
    try { const data = await api.submitTest(activeTest.id, { candidateName: 'Student', answers }); setResult(data); await refresh(); setNotice('Your test has been submitted and evaluated.') }
    catch (err) { setError(err.message) } finally { setLoading(false) }
  }
  const optionKeys = ['A', 'B', 'C', 'D']
  return <>
    <PageIntro eyebrow="PRACTISE WITH PURPOSE" title="Mock exam centre" description="Create focused practice sets, answer questions and review instant results." />
    <div className="exam-layout">
      <form className="panel form-panel create-test-panel" onSubmit={createTest}>
        <div className="form-title"><span className="form-symbol blue-symbol">◉</span><div><h3>Build a mock test</h3><p>Choose a topic and test settings.</p></div></div>
        <label>Topic or subject</label><input value={topic} onChange={e => setTopic(e.target.value)} required />
        <div className="two-fields"><div><label>Difficulty</label><select value={difficulty} onChange={e => setDifficulty(e.target.value)}><option>Beginner</option><option>Intermediate</option><option>Advanced</option></select></div><div><label>Questions</label><select value={count} onChange={e => setCount(e.target.value)}>{[5, 10, 15, 20].map(n => <option key={n} value={n}>{n} questions</option>)}</select></div></div>
        <label>Time limit</label><select value={duration} onChange={e => setDuration(e.target.value)}><option value="10">10 minutes</option><option value="20">20 minutes</option><option value="30">30 minutes</option><option value="60">60 minutes</option></select>
        <button className="btn-primary full-btn" disabled={loading}>{loading ? <><span className="spinner"/> Creating...</> : <>Generate mock test <span>↗</span></>}</button>
        <small className="form-footnote">Questions are AI-generated practice material, not official past papers.</small>
      </form>
      <section className="panel tests-panel">
        <div className="panel-heading"><div><div className="eyebrow dark-eyebrow">READY WHEN YOU ARE</div><h3>Your mock tests</h3></div><span className="count-pill">{tests.length} tests</span></div>
        {tests.length ? <div className="test-list">{tests.map(test => <div className="test-row" key={test.id}><div className="test-doc-icon">▤</div><div className="test-row-main"><b>{test.topic}</b><small>{test.difficulty} · {test.questionCount} questions · {test.durationMinutes} min</small></div><button className="btn-outline" onClick={() => openTest(test.id)}>Start test ↗</button></div>)}</div> : <EmptyInline title="Your test library is empty" text="Create a mock test to begin practising." />}
      </section>
    </div>
    {activeTest && !result && <section className="panel test-taking-panel"><div className="test-taking-heading"><div><div className="eyebrow dark-eyebrow">ACTIVE MOCK TEST</div><h2>{activeTest.title}</h2><p>{activeTest.durationMinutes} minutes · {activeTest.questions.length} questions</p></div><button className="btn-ghost-light" onClick={() => setActiveTest(null)}>Close test ×</button></div><form onSubmit={submit}><div className="questions-list">{activeTest.questions.map((q, index) => <div className="question-card" key={q.id}><div className="question-number">QUESTION {String(index + 1).padStart(2, '0')}</div><h3>{q.prompt}</h3><div className="option-grid">{optionKeys.map(key => <label className={`option-choice ${answers[q.id] === key ? 'chosen' : ''}`} key={key}><input type="radio" name={`q-${q.id}`} checked={answers[q.id] === key} onChange={() => setAnswers(current => ({ ...current, [q.id]: key }))}/><span className="option-letter">{key}</span><span>{q[`option${key}`]}</span></label>)}</div></div>)}</div><div className="submit-test-bar"><span>{Object.keys(answers).length} / {activeTest.questions.length} answered</span><button className="btn-primary" disabled={loading}>{loading ? 'Submitting...' : 'Submit answers →'}</button></div></form></section>}
    {result && <section className="panel result-panel"><div className="result-top"><div><div className="eyebrow dark-eyebrow">YOUR RESULT</div><h2>Test complete.</h2><p>{result.performanceMessage}</p></div><div className="score-circle"><strong>{result.percentage}%</strong><small>{result.score} / {result.totalQuestions}</small></div></div><div className="review-list">{result.review.map((item, i) => <div className="review-item" key={item.questionId}><div className={`review-mark ${item.correct ? 'right' : 'wrong'}`}>{item.correct ? '✓' : '×'}</div><div><b>Q{i + 1}. {item.prompt}</b><small>Your answer: {item.selectedOption || 'Not answered'} · Correct answer: {item.correctOption}</small><p>{item.explanation}</p></div></div>)}</div><button className="btn-primary" onClick={() => { setResult(null); setActiveTest(null); setAnswers({}) }}>Back to mock tests</button></section>}
  </>
}

function WritingCoach({ examType, loading, setLoading, setError, setNotice }) {
  const [taskType, setTaskType] = useState(examType === 'IELTS' ? 'Writing Task 2' : 'GS Mains answer')
  const [prompt, setPrompt] = useState(examType === 'IELTS' ? 'Some people believe that technology has made communication easier. To what extent do you agree or disagree?' : 'Discuss the significance of Fundamental Rights in the Indian constitutional framework.')
  const [answer, setAnswer] = useState('')
  const [evaluation, setEvaluation] = useState(null)
  useEffect(() => { setTaskType(examType === 'IELTS' ? 'Writing Task 2' : 'GS Mains answer'); setEvaluation(null) }, [examType])
  async function evaluate(e) {
    e.preventDefault(); setLoading(true); setError('')
    try { setEvaluation(await api.evaluate({ examType, taskType, prompt, answer })); setNotice('Your answer feedback is ready.') }
    catch (err) { setError(err.message) } finally { setLoading(false) }
  }
  return <>
    <PageIntro eyebrow="IMPROVE YOUR ANSWERS" title="AI writing coach" description={examType === 'IELTS' ? 'Get structured IELTS writing feedback across the key assessment criteria.' : 'Practise mains-style answers and receive structured feedback on relevance, depth and presentation.'} />
    <div className="coach-grid"><form className="panel coach-form" onSubmit={evaluate}><div className="form-title"><span className="form-symbol">✎</span><div><h3>Submit your answer</h3><p>Include the question and your complete response.</p></div></div><label>Task type</label><select value={taskType} onChange={e => setTaskType(e.target.value)}>{(examType === 'IELTS' ? ['Writing Task 1', 'Writing Task 2', 'Speaking practice transcript'] : ['GS Mains answer', 'Essay', 'Ethics case study']).map(x => <option key={x}>{x}</option>)}</select><label>Question / task</label><textarea rows="4" value={prompt} onChange={e => setPrompt(e.target.value)} required/><label>Your answer</label><textarea rows="11" value={answer} onChange={e => setAnswer(e.target.value)} placeholder="Write or paste your answer here..." required/><button className="btn-primary full-btn" disabled={loading || !answer.trim()}>{loading ? 'Evaluating...' : 'Evaluate my answer ✦'}</button></form><section className="panel coach-result"><div className="eyebrow dark-eyebrow">FEEDBACK REPORT</div>{evaluation ? <><div className="assessment-note">{evaluation.scoringNote}</div><div className="markdown-body"><ReactMarkdown remarkPlugins={[remarkGfm]}>{evaluation.evaluation}</ReactMarkdown></div><span className="source-tag">{evaluation.generationSource}</span></> : <div className="preview-empty"><div className="coach-art">✎<span>✦</span></div><h3>Your feedback will appear here.</h3><p>Submit a written response to receive detailed feedback, improvement suggestions and a practice-focused assessment.</p></div>}</section></div>
  </>
}

function Tutor({ examType, loading, setLoading, setError }) {
  const [messages, setMessages] = useState([{ role: 'assistant', text: `Hello! I’m your ${examType} study tutor. What would you like to understand or practise today?` }])
  const [input, setInput] = useState('')
  useEffect(() => { setMessages([{ role: 'assistant', text: `Hello! I’m your ${examType} study tutor. What would you like to understand or practise today?` }]) }, [examType])
  async function send(e) {
    e.preventDefault(); if (!input.trim()) return
    const text = input.trim(); setInput(''); setMessages(items => [...items, { role: 'user', text }]); setLoading(true); setError('')
    try { const response = await api.chat({ examType, message: text }); setMessages(items => [...items, { role: 'assistant', text: response.reply, refs: response.referencesUsed, source: response.generationSource }]) }
    catch (err) { setError(err.message) } finally { setLoading(false) }
  }
  return <>
    <PageIntro eyebrow="ASK. EXPLORE. UNDERSTAND." title="Your AI study tutor" description="Ask questions, explore tricky topics and get explanations adapted to your exam." />
    <div className="panel tutor-panel"><div className="tutor-header"><div className="tutor-avatar">✧</div><div><b>PrepPilot Tutor</b><small><span className="online-dot"/> {examType} learning assistant · local model</small></div><span className="private-label">PRIVATE SESSION</span></div><div className="chat-feed">{messages.map((message, i) => <div className={`chat-line ${message.role}`} key={i}><div className="chat-avatar">{message.role === 'assistant' ? '✧' : 'S'}</div><div className="chat-bubble"><ReactMarkdown remarkPlugins={[remarkGfm]}>{message.text}</ReactMarkdown>{message.refs > 0 && <small className="ref-count">Used {message.refs} reference(s) from your study library.</small>}</div></div>)}{loading && <div className="chat-line assistant"><div className="chat-avatar">✧</div><div className="chat-bubble typing"><i/><i/><i/></div></div>}</div><form className="chat-composer" onSubmit={send}><input value={input} onChange={e => setInput(e.target.value)} placeholder={`Ask anything about ${examType}...`} disabled={loading}/><button className="send-btn" disabled={loading || !input.trim()}>↑</button></form><div className="chat-hint">Press send to ask your tutor. Verify important facts with official sources.</div></div>
  </>
}

function Library({ examType, loading, setLoading, setError, setNotice }) {
  const [title, setTitle] = useState('My study notes')
  const [source, setSource] = useState('')
  const [sourceDate, setSourceDate] = useState('')
  const [content, setContent] = useState('')
  async function ingest(e) {
    e.preventDefault(); setLoading(true); setError('')
    try { await api.ingest({ examType, title, source, sourceDate, content }); setNotice('Material indexed in your RAG study library.'); setContent('') }
    catch (err) { setError(err.message) } finally { setLoading(false) }
  }
  return <>
    <PageIntro eyebrow="YOUR KNOWLEDGE BASE" title="Study library" description="Add trusted notes and reference material. The AI tutor can retrieve relevant passages while answering your questions." />
    <div className="library-grid"><form className="panel form-panel" onSubmit={ingest}><div className="form-title"><span className="form-symbol">▣</span><div><h3>Add reference material</h3><p>Paste notes, syllabus extracts or source text.</p></div></div><label>Title</label><input value={title} onChange={e => setTitle(e.target.value)} required/><label>Source / organisation (optional)</label><input value={source} onChange={e => setSource(e.target.value)} placeholder="e.g. Official exam syllabus"/><label>Source date (optional)</label><input value={sourceDate} onChange={e => setSourceDate(e.target.value)} placeholder="e.g. 2026-11-30"/><label>Text content</label><textarea rows="12" value={content} onChange={e => setContent(e.target.value)} placeholder="Paste your material here..." required/><button className="btn-primary full-btn" disabled={loading || !content.trim()}>{loading ? 'Indexing...' : 'Add to AI library ↗'}</button></form><div className="library-info"><div className="library-graphic"><div className="stack-card card-a"/><div className="stack-card card-b"/><div className="stack-card card-c"><span>✦</span><b>YOUR<br/>KNOWLEDGE</b><small>RAG INDEX</small></div></div><div className="eyebrow dark-eyebrow">HOW IT WORKS</div><h3>Answers grounded in your material.</h3><p>When you ask the tutor a question, PrepPilot searches the vector index for relevant passages and adds them as context for the local language model.</p><div className="library-step"><span>01</span><div><b>Add a source</b><small>Paste content and identify its exam module.</small></div></div><div className="library-step"><span>02</span><div><b>Create embeddings</b><small>Ollama converts text into local embeddings stored in PostgreSQL pgvector.</small></div></div><div className="library-step"><span>03</span><div><b>Retrieve and explain</b><small>Relevant passages are included in matching tutor requests.</small></div></div><div className="library-caution">Use material you are authorised to store. The initial version accepts pasted text; PDF upload and extraction are future enhancements.</div></div></div>
  </>
}

export default App
