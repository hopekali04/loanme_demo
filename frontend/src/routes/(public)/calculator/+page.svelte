<script lang="ts">
	import Calculator from '#lib/components/Calculator.svelte';
	import PageHeader from '#lib/components/PageHeader.svelte';

	let { data } = $props();
</script>

<div class="mx-auto max-w-6xl px-4 py-8 sm:px-6">
	<PageHeader title="Calculator" description="Work out the payments before you apply. You need an account only to apply." />
	<Calculator products={data.products} applyHref="/applications/new" />
</div>
