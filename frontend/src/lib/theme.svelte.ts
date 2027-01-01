export type ThemeChoice = 'system' | 'light' | 'dark';

let choice = $state<ThemeChoice>((localStorage.getItem('theme') as ThemeChoice | null) ?? 'system');
const systemDark = matchMedia('(prefers-color-scheme: dark)');
let systemIsDark = $state(systemDark.matches);

systemDark.addEventListener('change', (event) => {
	systemIsDark = event.matches;
	apply();
});

function apply() {
	document.documentElement.dataset.theme = theme.dark ? 'dark' : 'light';
}

export const theme = {
	get choice() {
		return choice;
	},
	get dark() {
		return choice === 'dark' || (choice === 'system' && systemIsDark);
	},
	set(next: ThemeChoice) {
		choice = next;
		if (next === 'system') localStorage.removeItem('theme');
		else localStorage.setItem('theme', next);
		apply();
	}
};
