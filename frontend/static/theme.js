// Runs before the first paint so a dark-mode user never sees a white flash.
(function () {
	var choice = localStorage.getItem('theme');
	var dark = choice === 'dark' || (choice !== 'light' && matchMedia('(prefers-color-scheme: dark)').matches);
	document.documentElement.dataset.theme = dark ? 'dark' : 'light';
})();
