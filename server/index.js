const http = require("http");

const PORT = process.env.PORT || 3000;
const API_KEY = process.env.GEMINI_API_KEY;

const server = http.createServer((req, res) => {
  res.setHeader("Content-Type", "application/json; charset=utf-8");

  if (req.method !== "POST" || req.url !== "/chat") {
    res.end(JSON.stringify({ reply: "Server is running" }));
    return;
  }

  let body = "";
  req.on("data", (chunk) => { body += chunk; });
  req.on("end", async () => {
    try {
      const message = JSON.parse(body).message || "";
      if (!API_KEY) {
        res.end(JSON.stringify({ reply: "সার্ভারে API Key বসানো হয়নি।" }));
        return;
      }
      const url = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent?key=" + API_KEY;
      const response = await fetch(url, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify({
          contents: [{ parts: [{ text: "তুমি ডেইলি ক্রাইম সহকারী। বাংলায় ছোট করে উত্তর দাও। প্রশ্ন: " + message }] }]
        })
      });
      const data = await response.json();
      const reply = data.candidates[0].content.parts[0].text;
      res.end(JSON.stringify({ reply: reply }));
    } catch (e) {
      res.end(JSON.stringify({ reply: "দুঃখিত, AI উত্তর দিতে পারলো না।" }));
    }
  });
});

server.listen(PORT, () => console.log("Server running on port " + PORT));
