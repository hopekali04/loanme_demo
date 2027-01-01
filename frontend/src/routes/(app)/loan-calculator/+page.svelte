<script lang="ts">
	import Calculator from '#lib/components/Calculator.svelte';
	import PageHeader from '#lib/components/PageHeader.svelte';

	let { data } = $props();
</script>

<PageHeader title="Calculator" description="Work out the payments before you apply." />
<Calculator products={data.products} applyHref="/applications/new" />
