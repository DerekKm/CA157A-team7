(() => {

    const key = "samepage-scroll";
    const current = new URL(window.location.href);

    const route = current.pathname.split("/").pop();

    const groupId = current.searchParams.get("groupId");

    const allowedActions = {
        "groups": ["groups"],
        "media": ["media"],
        "my-list": ["tracks/update", "tracks/remove"],
        "friends": [
            "friends",
            "sendFriendRequest",
            "acceptFriendRequest",
            "rejectFriendRequest",
            "removeFriend"
        ]
    };

    const base = current.pathname.substring(
        0, current.pathname.lastIndexOf("/") + 1
    );

    // Save scroll position before submitting a form.
    document.addEventListener("submit", function(event) {

        if (event.defaultPrevented) {
            return;
        }

        const form = event.target;
		const target = new URL(
		    form.getAttribute("action") || window.location.href,
		    window.location.href
		);
        const actions = allowedActions[route] || [];

        if (target.origin !== current.origin ||
            !actions.some(a => target.pathname === base + a)) {
            return;
        }

        const action = form.querySelector('[name="action"]');

        if (action && (
            action.value === "leaveGroup" ||
            action.value === "deleteGroup"
        )) {
            sessionStorage.removeItem(key);
            return;
        }

        sessionStorage.setItem(key, JSON.stringify({
            path: current.pathname,
            groupId: groupId,
            position: window.scrollY,
            time: Date.now()
        }));

    });

    // Restore scroll position when the page reloads.
    window.addEventListener("load", function() {

        const saved = sessionStorage.getItem(key);

        sessionStorage.removeItem(key);

        if (!saved) {
            return;
        }

        const data = JSON.parse(saved);

        if (data.path === current.pathname &&
            data.groupId === groupId &&
            Date.now() - data.time < 120000) {

            window.scrollTo(0, data.position);
        }

    });

})();