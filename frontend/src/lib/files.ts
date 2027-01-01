const MAX_BYTES = 10 * 1024 * 1024;

/** The server checks the content as well. This saves a slow upload that would be refused. */
export function fileProblem(file: File | undefined) {
	if (!file) return 'Choose a file';
	if (!/\.(pdf|jpe?g|png)$/i.test(file.name)) return 'Choose a PDF, JPG or PNG file';
	if (file.size > MAX_BYTES) return 'Choose a file of 10 MB or less';
	if (file.size === 0) return 'This file is empty. Choose another one';
}
