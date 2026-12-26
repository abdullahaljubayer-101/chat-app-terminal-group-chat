const terminals = [...document.querySelectorAll(".terminal")].map(setUp);
const notice = document.querySelector("#notice");
const socket = new WebSocket(`${location.origin.replace("http", "ws")}/chat`);

document.querySelector("#restart").addEventListener("click", () => location.reload());

socket.addEventListener("message", (event) => {
  const message = JSON.parse(event.data);
  const terminal = terminals[message.terminal];

  notice.textContent = "";
  if (message.ended) terminal.end();
  else terminal.show(message.text);
});

socket.addEventListener("close", (event) => {
  terminals.forEach((terminal) => terminal.stop());
  notice.textContent = event.code === 4000
    ? "Too many people are using the demo right now. Please try again in a few minutes."
    : "The demo stopped. The free server keeps it open for 5 minutes. Press Restart to start again.";
});

function setUp(box, number) {
  const screen = box.querySelector(".screen");
  const output = document.createElement("span");
  const input = document.createElement("input");
  const startButton = document.createElement("button");
  let name = box.dataset.name;

  input.setAttribute("aria-label", `Type in ${box.querySelector("h2").textContent}`);
  input.autocapitalize = "off";
  input.autocomplete = "off";
  input.spellcheck = false;
  input.enterKeyHint = "send";
  input.maxLength = 500;
  input.hidden = true;

  startButton.type = "button";
  startButton.textContent = "Start again";
  startButton.hidden = true;

  screen.append(output, input, startButton);

  function write(text, className) {
    const part = document.createElement("span");
    part.textContent = text;
    part.className = className;
    output.append(part);
    screen.scrollTop = screen.scrollHeight;
  }

  function send(line) {
    write(line + "\n", "typed");
    socket.send(JSON.stringify({ terminal: number, line }));
  }

  input.addEventListener("keydown", (event) => {
    if (event.key !== "Enter" || event.isComposing) return;
    send(input.value);
    input.value = "";
  });

  startButton.addEventListener("click", () => {
    startButton.hidden = true;
    socket.send(JSON.stringify({ terminal: number, start: true }));
  });

  screen.addEventListener("click", () => {
    // Do not steal the focus while the user is selecting text.
    if (getSelection().isCollapsed) input.focus({ preventScroll: true });
  });

  return {
    show(text) {
      write(text, "");
      input.hidden = false;

      // The page answers the first question by itself, so everybody is in the chat right away.
      if (name && text.endsWith("Your name: ")) {
        send(name);
        name = "";
      }
    },
    end() {
      input.hidden = true;
      startButton.hidden = false;
      screen.scrollTop = screen.scrollHeight;
    },
    stop() {
      input.hidden = true;
      startButton.hidden = true;
    },
  };
}
