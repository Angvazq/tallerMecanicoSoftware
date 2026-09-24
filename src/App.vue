<script setup>
import { ref, computed } from 'vue'
import { ArrowLeft, ArrowRight, CheckCircle2, Eye, EyeOff, LockKeyhole, Mail, ShieldCheck, UserRound, Wrench } from 'lucide-vue-next'

const screen = ref('login')
const role = ref('cliente')
const showPassword = ref(false)
const submitted = ref(false)
const error = ref('')
const email = ref('')
const password = ref('')
const name = ref('')
const message = computed(() => screen.value === 'forgot' ? 'Te enviaremos instrucciones para restablecer tu contraseña.' : '')

async function submit() {
  error.value = ''
  const endpoint = screen.value === 'login' ? '/api/auth/login' : screen.value === 'register' ? '/api/auth/register' : '/api/auth/forgot-password'
  const payload = screen.value === 'login' ? { email: email.value, password: password.value } : screen.value === 'register' ? { fullName: name.value, email: email.value, password: password.value, role: role.value.toUpperCase() } : { email: email.value }
  try {
    const response = await fetch(endpoint, { method: 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(payload) })
    const data = await response.json()
    if (!response.ok) throw new Error(data.message || 'No se pudo completar la solicitud.')
    submitted.value = true
  } catch (e) {
    error.value = e.message === 'Failed to fetch' ? 'No se pudo conectar con el servidor. Intenta de nuevo en unos momentos.' : e.message
  }
}
</script>

<template>
  <main class="min-h-screen overflow-hidden bg-[#f8f9fc] p-4 sm:p-7 lg:p-10">
    <section class="mx-auto grid min-h-[calc(100vh-2rem)] max-w-[1320px] overflow-hidden rounded-[28px] bg-white shadow-[0_24px_70px_rgba(26,43,72,.10)] lg:min-h-[720px] lg:grid-cols-[1.08fr_.92fr]">
      <aside class="relative hidden overflow-hidden bg-[#102a45] p-12 text-white lg:block">
        <div class="absolute -left-20 top-28 h-64 w-64 rounded-full border border-white/10"></div>
        <div class="absolute -bottom-28 -right-20 h-96 w-96 rounded-full bg-[#1f7190]/40 blur-2xl"></div>
        <div class="relative flex h-full flex-col">
          <div class="flex items-center gap-3 text-lg font-bold tracking-tight"><span class="grid h-10 w-10 place-items-center rounded-xl bg-[#e8b64b] text-[#102a45]"><Wrench :size="21" /></span>Taller Norte</div>
          <div class="my-auto max-w-md">
            <div class="mb-6 inline-flex items-center gap-2 rounded-full border border-white/15 bg-white/10 px-3 py-1.5 text-xs font-semibold text-[#f4cf72]"><span class="h-1.5 w-1.5 rounded-full bg-[#e8b64b]"></span>GESTIÓN INTELIGENTE</div>
            <h1 class="text-5xl font-semibold leading-[1.08] tracking-[-.04em]">Tu taller,<br><span class="text-[#f1c95f]">siempre en orden.</span></h1>
            <p class="mt-6 max-w-sm text-base leading-7 text-slate-300">Controla reparaciones, mantén informados a tus clientes y haz que cada vehículo vuelva a rodar con confianza.</p>
          </div>
          <div class="flex items-center gap-6 text-sm text-slate-300"><span class="flex items-center gap-2"><CheckCircle2 :size="16" class="text-[#e8b64b]"/> Órdenes en tiempo real</span><span class="flex items-center gap-2"><ShieldCheck :size="16" class="text-[#e8b64b]"/> Información segura</span></div>
        </div>
      </aside>

      <section class="relative flex items-center justify-center px-6 py-12 sm:px-12 lg:px-16">
        <div class="absolute right-7 top-7 flex items-center gap-2 text-xs font-medium text-slate-500"><span class="hidden sm:inline">¿Necesitas ayuda?</span><button class="rounded-full border border-slate-200 px-3 py-1.5 text-slate-700 transition hover:border-[#1b6683] hover:text-[#1b6683]">Soporte</button></div>
        <div class="w-full max-w-[390px]">
          <div class="mb-9 lg:hidden"><div class="flex items-center gap-2 font-bold"><span class="grid h-9 w-9 place-items-center rounded-xl bg-[#e8b64b] text-[#102a45]"><Wrench :size="19" /></span>Taller Norte</div></div>
          <template v-if="submitted">
            <div class="rounded-3xl border border-emerald-100 bg-emerald-50 p-7 text-center"><CheckCircle2 class="mx-auto text-emerald-600" :size="44"/><h2 class="mt-5 text-2xl font-bold">{{ screen === 'login' ? 'Sesión iniciada' : screen === 'register' ? 'Cuenta creada' : 'Revisa tu correo' }}</h2><p class="mt-2 text-sm leading-6 text-slate-600">{{ screen === 'login' ? 'Tus credenciales fueron verificadas correctamente.' : screen === 'register' ? 'Tu cuenta se registró correctamente. Ya puedes iniciar sesión.' : 'Si existe una cuenta con ese correo, recibirás instrucciones para continuar.' }}</p><button @click="screen='login'; submitted=false" class="mt-6 text-sm font-bold text-[#1b6683]">{{ screen === 'login' ? 'Continuar' : 'Volver al inicio de sesión' }}</button></div>
          </template>
          <template v-else>
            <button v-if="screen !== 'login'" @click="screen='login'" class="mb-7 flex items-center gap-2 text-sm font-semibold text-slate-500 hover:text-[#1b6683]"><ArrowLeft :size="17"/> Volver</button>
            <p class="mb-3 text-xs font-bold tracking-[.14em] text-[#1b6683]">BIENVENIDO</p>
            <h2 class="text-3xl font-bold tracking-[-.035em] text-[#17253a]">{{ screen === 'login' ? 'Inicia sesión' : screen === 'register' ? 'Crea tu cuenta' : 'Recupera tu acceso' }}</h2>
            <p class="mt-3 text-sm leading-6 text-slate-500">{{ screen === 'login' ? 'Ingresa tus datos para administrar el taller.' : screen === 'register' ? 'Empieza a gestionar tu vehículo o tu equipo.' : message }}</p>
            <form @submit.prevent="submit" class="mt-8 space-y-4">
              <label v-if="screen === 'register'" class="block"><span class="mb-1.5 block text-sm font-semibold text-slate-700">Nombre completo</span><span class="relative block"><UserRound class="absolute left-4 top-3.5 text-slate-400" :size="18"/><input v-model="name" required placeholder="Ej. Mariana López" class="w-full rounded-xl border border-slate-200 bg-white py-3 pl-11 pr-4 text-sm outline-none transition placeholder:text-slate-400 focus:border-[#287692] focus:ring-4 focus:ring-[#287692]/10"/></span></label>
              <label class="block"><span class="mb-1.5 block text-sm font-semibold text-slate-700">Correo electrónico</span><span class="relative block"><Mail class="absolute left-4 top-3.5 text-slate-400" :size="18"/><input v-model="email" required type="email" placeholder="nombre@correo.com" class="w-full rounded-xl border border-slate-200 bg-white py-3 pl-11 pr-4 text-sm outline-none transition placeholder:text-slate-400 focus:border-[#287692] focus:ring-4 focus:ring-[#287692]/10"/></span></label>
              <template v-if="screen !== 'forgot'"><label class="block"><span class="mb-1.5 block text-sm font-semibold text-slate-700">Contraseña</span><span class="relative block"><LockKeyhole class="absolute left-4 top-3.5 text-slate-400" :size="18"/><input v-model="password" required :type="showPassword ? 'text' : 'password'" placeholder="••••••••" class="w-full rounded-xl border border-slate-200 bg-white py-3 pl-11 pr-11 text-sm outline-none transition placeholder:text-slate-400 focus:border-[#287692] focus:ring-4 focus:ring-[#287692]/10"/><button type="button" @click="showPassword=!showPassword" class="absolute right-3.5 top-3 text-slate-400 hover:text-slate-600"><EyeOff v-if="showPassword" :size="18"/><Eye v-else :size="18"/></button></span></label>
              <div v-if="screen === 'login'" class="flex justify-end"><button type="button" @click="screen='forgot'" class="text-sm font-semibold text-[#1b6683] hover:underline">¿Olvidaste tu contraseña?</button></div></template>
              <fieldset v-if="screen === 'register'" class="pt-1"><legend class="mb-2 text-sm font-semibold text-slate-700">Quiero registrarme como</legend><div class="grid grid-cols-2 gap-3"><button type="button" @click="role='cliente'" :class="role==='cliente' ? 'border-[#1b6683] bg-[#edf7fa] text-[#175a74]' : 'border-slate-200 text-slate-500'" class="rounded-xl border p-3 text-sm font-semibold transition">Cliente</button><button type="button" @click="role='empleado'" :class="role==='empleado' ? 'border-[#1b6683] bg-[#edf7fa] text-[#175a74]' : 'border-slate-200 text-slate-500'" class="rounded-xl border p-3 text-sm font-semibold transition">Empleado</button></div></fieldset>
              <button class="mt-2 flex w-full items-center justify-center gap-2 rounded-xl bg-[#1b6683] py-3.5 text-sm font-bold text-white shadow-[0_9px_18px_rgba(27,102,131,.18)] transition hover:bg-[#15566f] active:scale-[.99]">{{ screen === 'login' ? 'Entrar al sistema' : screen === 'register' ? 'Crear mi cuenta' : 'Enviar instrucciones' }} <ArrowRight :size="17"/></button>
              <p v-if="error" role="alert" class="rounded-xl bg-red-50 px-3 py-2.5 text-center text-sm text-red-700">{{ error }}</p>
            </form>
            <p v-if="screen !== 'forgot'" class="mt-7 text-center text-sm text-slate-500">{{ screen === 'login' ? '¿Aún no tienes una cuenta?' : '¿Ya tienes una cuenta?' }} <button @click="screen=screen==='login' ? 'register' : 'login'" class="font-bold text-[#1b6683] hover:underline">{{ screen === 'login' ? 'Regístrate' : 'Inicia sesión' }}</button></p>
            <p v-if="screen === 'login'" class="mt-8 text-center text-xs text-slate-400">Al continuar, aceptas los términos de uso y aviso de privacidad.</p>
          </template>
        </div>
      </section>
    </section>
  </main>
</template>
