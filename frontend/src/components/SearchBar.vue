<template>
  <div class="search-bar">
    <slot />
  </div>
</template>

<script setup>
</script>

<style scoped>
.search-bar {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 16px;
  padding: 16px;
  margin-bottom: 16px;
  background: #ffffff;
  border: 1px solid var(--cj-line);
  border-radius: 8px;
}
</style>