const { onCall, HttpsError } = require("firebase-functions/v2/https");
const admin = require("firebase-admin");
const crypto = require("crypto");

admin.initializeApp();
const db = admin.firestore();

function hashPassword(password, salt) {
  return crypto.scryptSync(password, salt, 64).toString("hex");
}

async function ensureAdminSecurityDoc() {
  const ref = db.collection("admin_security").doc("credentials");
  const snap = await ref.get();
  if (!snap.exists) {
    const salt = crypto.randomBytes(16).toString("hex");
    const hash = hashPassword("2014", salt);
    await ref.set({
      salt,
      hash,
      updatedAt: Date.now()
    });
    return { salt, hash };
  }
  return snap.data();
}

exports.verifyAdminPassword = onCall(async (request) => {
  const password = request.data?.password;
  if (!password || typeof password !== "string") {
    throw new HttpsError("invalid-argument", "Password is required.");
  }

  const creds = await ensureAdminSecurityDoc();
  const computed = hashPassword(password, creds.salt);
  const valid = crypto.timingSafeEqual(
    Buffer.from(computed, "hex"),
    Buffer.from(creds.hash, "hex")
  );

  if (!valid) {
    return { valid: false };
  }

  const customToken = await admin.auth().createCustomToken("man_of_fajr_admin", {
    admin: true
  });

  return { valid: true, customToken };
});

exports.changeAdminPassword = onCall(async (request) => {
  if (!request.auth || request.auth.token?.admin !== true) {
    throw new HttpsError("permission-denied", "Admin authentication required.");
  }

  const { currentPassword, newPassword } = request.data || {};
  if (!currentPassword || !newPassword || newPassword.length < 4) {
    throw new HttpsError("invalid-argument", "Valid current and new passwords are required.");
  }

  const ref = db.collection("admin_security").doc("credentials");
  const creds = await ensureAdminSecurityDoc();
  const computed = hashPassword(currentPassword, creds.salt);
  const valid = crypto.timingSafeEqual(
    Buffer.from(computed, "hex"),
    Buffer.from(creds.hash, "hex")
  );

  if (!valid) {
    return { success: false };
  }

  const newSalt = crypto.randomBytes(16).toString("hex");
  const newHash = hashPassword(newPassword, newSalt);
  await ref.set({
    salt: newSalt,
    hash: newHash,
    updatedAt: Date.now()
  });

  return { success: true };
});

exports.sendAnnouncementToAll = onCall(async (request) => {
  if (!request.auth || request.auth.token?.admin !== true) {
    throw new HttpsError("permission-denied", "Admin authentication required.");
  }

  const { title, body, category } = request.data || {};
  if (!title || !body) {
    throw new HttpsError("invalid-argument", "Title and body are required.");
  }

  const now = Date.now();
  const cat = category || "Islamic Announcement";

  await db.collection("announcements").add({
    title,
    body,
    category: cat,
    createdAt: now,
    sentBy: "Admin"
  });

  const message = {
    topic: "all_members",
    notification: {
      title,
      body
    },
    data: {
      title,
      body,
      category: cat
    },
    android: {
      priority: "high",
      notification: {
        channelId: "man_of_fajr_announcements"
      }
    }
  };

  const response = await admin.messaging().send(message);

  await db.collection("notification_logs").add({
    title,
    body,
    type: cat,
    sentAt: now,
    status: "sent",
    fcmMessageId: response
  });

  return { success: true, messageId: response };
});
