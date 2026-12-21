<template>
  <div class="auth">
    <div class="auth-left">
      <div class="auth-brand">
        <div class="brand-logo">兼</div>
        <div class="brand-txt">
          <b>校园兼职招聘系统</b>
          <span>CAMPUS PART-TIME RECRUITMENT</span>
        </div>
      </div>
      <h1 v-html="title" />
      <p>{{ desc }}</p>
      <div class="auth-feats">
        <div v-for="f in features" :key="f.title" class="feat">
          <b>{{ f.title }}</b>
          <span>{{ f.desc }}</span>
        </div>
      </div>
    </div>
    <div class="auth-right">
      <div class="auth-box" :class="{ wide }">
        <slot />
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: { type: String, required: true },
  desc: { type: String, default: '' },
  features: { type: Array, default: () => [] },
  wide: { type: Boolean, default: false }
})
</script>