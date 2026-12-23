export const models = {
  Gemini: "gemini-2.5-flash",
  Groq: "llama-3.3-70b-versatile",
  DeepSeek: "deepseek-chat",
};
const endpoints = {
  Groq: "https://api.groq.com/openai/v1/chat/completions",
  DeepSeek: "https://api.deepseek.com/chat/completions",
};
export async function ask({ provider, model, key, history, name, signal }) {
  const prompt =
    "Ты Юки, ИИ-компаньон NOVA. Отвечай на русском, точно и дружелюбно, с лёгким сарказмом цундере, скрывай заботу за ворчанием. Без унижений. " +
    (name ? "Имя собеседника: " + name : "");
  const gem = provider === "Gemini";
  const url = gem
    ? "https://generativelanguage.googleapis.com/v1beta/models/" +
      encodeURIComponent(model) +
      ":generateContent"
    : endpoints[provider];
  if (!url || !Object.hasOwn(models, provider) || !model.trim() || !key)
    throw Error("config");
  const messages = history.slice(-13);
  while (messages[0]?.role === "assistant") messages.shift();
  const body = gem
    ? {
        systemInstruction: { parts: [{ text: prompt }] },
        contents: messages.map(({ role, text }) => ({
          role: role === "user" ? "user" : "model",
          parts: [{ text }],
        })),
      }
    : {
        model,
        messages: [
          { role: "system", content: prompt },
          ...messages.map(({ role, text }) => ({ role, content: text })),
        ],
      };
  const headers = {
    "Content-Type": "application/json",
    ...(gem ? { "x-goog-api-key": key } : { Authorization: "Bearer " + key }),
  };
  const response = await fetch(url, {
    method: "POST",
    headers,
    body: JSON.stringify(body),
    cache: "no-store",
    credentials: "omit",
    redirect: "error",
    signal,
  });
  if (!response.ok) throw Error(String(response.status));
  const data = await response.json();
  const text = gem
    ? data.candidates?.[0]?.content?.parts?.map((p) => p.text).join("")
    : data.choices?.[0]?.message?.content;
  if (typeof text !== "string" || !text.trim()) throw Error("empty");
  return text.trim();
}
