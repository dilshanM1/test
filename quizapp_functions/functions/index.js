const functions = require("firebase-functions");
const express = require("express");
const app = express();
app.use(express.json());

// ------------------------------
// ROOT TEST ENDPOINT
// ------------------------------

app.get("/", (req, res) => {
  res.send("Braita Firebase Backend Working!");
});

// ------------------------------
// IDEAMART ENDPOINTS
// ------------------------------

// 1. REGISTER (Send OTP)
app.post("/ideamart/register", (req, res) => {
  console.log("Register Request:", req.body);
  res.send("Register Endpoint OK");
});

// 2. OTP CALLBACK
app.post("/ideamart/otp", (req, res) => {
  console.log("OTP Callback Data:", req.body);
  res.send("OTP Callback OK");
});

// 3. SUBSCRIPTION CALLBACK
app.post("/ideamart/subscribe", (req, res) => {
  console.log("Subscription Callback:", req.body);
  res.send("Subscription OK");
});

// 4. RENEWAL CALLBACK
app.post("/ideamart/renew", (req, res) => {
  console.log("Renewal Callback:", req.body);
  res.send("Renew OK");
});

// 5. UNSUBSCRIBE CALLBACK
app.post("/ideamart/unsubscribe", (req, res) => {
  console.log("Unsubscribe Callback:", req.body);
  res.send("Unsubscribe OK");
});

// EXPORT API
exports.api = functions.https.onRequest(app);
