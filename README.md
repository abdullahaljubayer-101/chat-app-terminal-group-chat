# 👥 Terminal Group Chat

<p>
  <img alt="Java 17+" src="https://img.shields.io/badge/Java-17+-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white">
  <img alt="Terminal app" src="https://img.shields.io/badge/terminal-app-8A3F6B?style=for-the-badge&logo=gnometerminal&logoColor=white">
  <img alt="License: MIT" src="https://img.shields.io/badge/license-MIT-3FB950?style=for-the-badge">
</p>

A group chat in the terminal. Everybody picks a name, and each message goes to everybody else.

### 🔗 [Try the live demo](https://chat-app-terminal-group-chat.vercel.app)

It runs in your browser, nothing to install. You play Alice, Bob and Charlie, and only you can see your chat. The free demo stops after 5 minutes.

## 📸 Screenshot

![Four terminals: the server, Alice, Bob and Charlie](screenshots/chat.png)

## ✨ What it does

- 👥 Many people can chat at the same time
- 📢 Shows when somebody joins or leaves
- 🏷️ Every name is used only once, so you always know who is writing
- 🌍 Works with every language and with emojis
- 💻 Works on one computer, or on many in the same network

## 🚀 Run it on your computer

You need [Java 17 or newer](https://adoptium.net).

```bash
git clone https://github.com/abdullahaljubayer-101/chat-app-terminal-group-chat.git
cd chat-app-terminal-group-chat
javac -d out src/*.java
java -cp out Server
```

Now open one more terminal in the same folder for every person:

```bash
java -cp out Client
```

Type `bye` to leave. Press `Ctrl+C` in the server's terminal to close the chat for everybody.

If another program already uses port 1234, add a different one: `java -cp out Server 5000` and `java -cp out Client localhost 5000`.

### On more computers

Start the server on one computer. On the others, add the address of the first computer:

```bash
java -cp out Client 192.168.0.5
```

To find the address of the first computer, run `ipconfig getifaddr en0` on a Mac, `hostname -I` on Linux or `ipconfig` on Windows. A firewall may ask you to allow Java.

> [!NOTE]
> Messages are not encrypted, so only use it on a network you trust.

## 📂 What's inside

```text
chat-app-terminal-group-chat/
├── src/
│   ├── Server.java          # opens the chat and lets people in
│   ├── ClientHandler.java   # looks after one person: name, messages, leaving
│   └── Client.java          # what every person starts
├── web/                     # puts the same programs on a web page
└── screenshots/
```

## 🧠 What I practiced

- Giving every person their own thread, so nobody has to wait for somebody else
- Sharing one list safely between many threads
- Letting the server check the names, so nobody can write as somebody else

## 🔗 My other chat apps

- [Terminal Chat for Two](https://github.com/abdullahaljubayer-101/chat-app-terminal-one-to-one): the first version, for two people in the terminal
- [Chat App](https://github.com/abdullahaljubayer-101/chat-app-gui-one-to-one): for two people, with a real window

## 📄 License

[MIT](LICENSE). You are free to use, change and share this code.

---

Made by **Abdullah Al Jubayer** · [GitHub](https://github.com/abdullahaljubayer-101) · [Portfolio](https://abdullahaljubayer.com)
