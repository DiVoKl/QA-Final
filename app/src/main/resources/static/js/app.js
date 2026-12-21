// Keeps the unread counter up to date. The server does not count these requests as user activity.
(() => {
  const link = document.getElementById("notifications-link");
  if (!link) return;
  const badge = document.getElementById("unread");

  const timer = setInterval(async () => {
    try {
      const response = await fetch(link.dataset.poll, { redirect: "manual" });
      if (!response.ok) {
        clearInterval(timer); // The session has ended. The next click leads to the login page.
        return;
      }
      const { unread } = await response.json();
      badge.textContent = unread;
      badge.hidden = unread === 0;
    } catch {
      // The server cannot be reached at the moment. Try again next time.
    }
  }, 10_000);
})();
