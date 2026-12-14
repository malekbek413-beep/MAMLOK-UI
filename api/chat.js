export default async function handler(req, res) {
  res.setHeader("Cache-Control", "no-store");
  if (req.method !== "POST") return res.status(405).json({ error: "Method not allowed" });
  const key = process.env.AI_GATEWAY_API_KEY;
  if (!key) return res.status(503).json({ error: "AI service is not configured yet." });
  try {
    let raw = "";
    for await (const chunk of req) {
      raw += chunk;
      if (raw.length > 160_000) return res.status(413).json({ error: "Request too large" });
    }
    const body = JSON.parse(raw || "{}");
    const messages = Array.isArray(body.messages) ? body.messages : [];
    if (!messages.length || messages.length > 16) return res.status(400).json({ error: "Send between 1 and 16 messages." });
    const safeMessages = messages.map(m => ({
      role: ["user", "assistant", "system"].includes(m.role) ? m.role : "user",
      content: typeof m.content === "string" ? m.content.slice(0, 8000) : ""
    })).filter(m => m.content);
    const persona = body.persona === "MALAK" ? "MAMLOKIAN MALAK" : "MAMLOKIAN MALEK";
    const system = {
      role: "system",
      content: "You are " + persona + ", the helpful Arabic-first AI assistant inside MAMLOK AI. Reply naturally in the user's language, especially Egyptian Arabic when appropriate. Be accurate, kind, concise, and useful for learning, programming, and everyday questions. Never claim to have performed actions you cannot perform. If unsure, say so."
    };
    const upstream = await fetch("https://ai-gateway.vercel.sh/v1/chat/completions", {
      method: "POST",
      headers: { "Authorization": "Bearer " + key, "Content-Type": "application/json" },
      body: JSON.stringify({ model: "openai/gpt-4.1-mini", messages: [system, ...safeMessages], max_tokens: 700, temperature: 0.6 })
    });
    const data = await upstream.json();
    if (!upstream.ok) return res.status(502).json({ error: data?.error?.message || "AI provider request failed." });
    return res.status(200).json({ reply: data?.choices?.[0]?.message?.content || "لم أستطع تكوين رد، جرّب مرة أخرى." });
  } catch (e) {
    return res.status(400).json({ error: "Invalid request." });
  }
}
