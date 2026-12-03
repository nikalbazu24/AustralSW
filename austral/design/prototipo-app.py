import json, random
OUT = "/home/claude/austral-design/project/App.dc.html"
rnd = random.Random(7)

THEMES = {
 "Glaciar": dict(name="Glaciar", bg="#E3ECF1", surface="#F7FAFC", surface2="#D3E1E8", ink="#0F2A3D", muted="#4A6274", accent="#0B6F95", accentInk="#FFFFFF", veil="rgba(227,236,241,0.45)", line="#C2D3DD", ring="#0B6F95", fdisp="'Bricolage Grotesque', sans-serif", fbody="'Bricolage Grotesque', sans-serif", hs="100%", ls="-0.02em", scene="#B9D3E0", scene2="#8FB7CB",
   covers=["#0F4C6E","#2D7FA3","#7DB9CF","#18394F","#4F94B0","#A9CFDD","#225F80","#5E7C8F"],
   st={"Nativo":["#0B6F95","#FFFFFF"],"60":["#D6ECF3","#0B4F6B"],"30":["#DCE8EE","#33536A"],"auto":["#F6EBD3","#7A5410"],"nuevo":["#E2E8EC","#4A5A66"]}),
 "Aurora": dict(name="Aurora", bg="#121A3E", surface="#1B2453", surface2="#232D63", ink="#EEF0FF", muted="#AAB1DC", accent="#5BF0A8", accentInk="#062A1B", veil="rgba(10,14,36,0.5)", line="#2E3878", ring="#5BF0A8", fdisp="Syne, sans-serif", fbody="Manrope, sans-serif", hs="100%", ls="0.01em", scene="#1E2A66", scene2="#2C3A85",
   covers=["#2E3C8C","#6A3FA0","#1F6E78","#8A3F7E","#3B4FB0","#21806A","#5A2E8E","#2A5A9C"],
   st={"Nativo":["#5BF0A8","#062A1B"],"60":["#233C6E","#9FF5CB"],"30":["#2A2F66","#C9CEF5"],"auto":["#4A2F5E","#E6C2FF"],"nuevo":["#262D5C","#AAB1DC"]}),
 "Cordillera": dict(name="Cordillera", bg="#262A30", surface="#30353D", surface2="#383E47", ink="#F3F1EC", muted="#B5BAC2", accent="#F2A541", accentInk="#2A1A02", veil="rgba(20,22,26,0.5)", line="#454B55", ring="#F2A541", fdisp="Archivo, sans-serif", fbody="Archivo, sans-serif", hs="125%", ls="0.01em", scene="#3A4048", scene2="#4A515B",
   covers=["#5C4A3A","#3E5A55","#6E5C3E","#44505E","#7A4E3A","#4E5E44","#5E4A5A","#3A4A5E"],
   st={"Nativo":["#F2A541","#2A1A02"],"60":["#3B4A3E","#CFE8C9"],"30":["#3D434C","#E0E3E8"],"auto":["#4F3F2A","#F7D29A"],"nuevo":["#353A42","#B5BAC2"]}),
}
GAMES_OLD = [["Aventura en mundo abierto","Nativo","60 FPS nativo","42 h","Ayer",False],["Carreras arcade","60","60 FPS","18 h","Hace 3 días",True],["Plataformas 3D","30","30 FPS estables","9 h","La semana pasada",False],["RPG por turnos","30","30 FPS estables","61 h","Hoy",True],["Lucha 2D","60","60 FPS","5 h","Hace 2 semanas",False],["Puzzle cooperativo","auto","Ajustando perfil","2 h","Hace un mes",False],["Granja y vida","60","60 FPS","120 h","Hoy",True],["Shooter táctico","nuevo","Sin probar","0 h","Nunca",False]]

GAMES = [
 # titulo, estado, texto, horas, ultima, port posible, fps emulado, fps nativo, RAM que pide el port (GB)
 ["Aventura en mundo abierto","Nativo","60 FPS nativo","42 h","Ayer",True,30,60,8],
 ["Carreras arcade","60","60 FPS","18 h","Hace 3 días",True,60,60,6],
 ["Plataformas 3D","30","30 FPS estables","9 h","La semana pasada",False,30,0,0],
 ["RPG por turnos","30","30 FPS estables","61 h","Hoy",True,30,60,8],
 ["Lucha 2D","60","60 FPS","5 h","Hace 2 semanas",False,60,0,0],
 ["Puzzle cooperativo","auto","Ajustando perfil","2 h","Hace un mes",False,30,0,0],
 ["Granja y vida","60","60 FPS","120 h","Hoy",True,60,60,12],
 ["Shooter táctico","nuevo","Sin probar","0 h","Nunca",False,0,0,0]]
stars = "".join(f'<circle cx="{rnd.randint(10,950)}" cy="{rnd.randint(8,330)}" r="{rnd.choice([0.8,1.1,1.5])}" class="tw" style="animation-duration: {rnd.uniform(2.5,6):.1f}s; animation-delay: {rnd.uniform(0,5):.1f}s"></circle>' for _ in range(28))
AURORA = (f'<svg width="960" height="540" viewBox="0 0 960 540" style="position: absolute; inset: 0" fill="#FFFFFF">{stars}</svg>'
 '<div class="aurora" style="position: absolute; left: -50%; top: -120px; width: 200%; height: 220px; background: linear-gradient(90deg, rgba(91,240,168,0) 0%, rgba(91,240,168,0.32) 18%, rgba(181,123,255,0.30) 36%, rgba(91,240,168,0.26) 54%, rgba(120,170,255,0.24) 72%, rgba(91,240,168,0) 100%); border-radius: 50%"></div>'
 '<div class="aurora2" style="position: absolute; left: -60%; top: -40px; width: 220%; height: 160px; background: linear-gradient(90deg, rgba(181,123,255,0) 0%, rgba(181,123,255,0.18) 30%, rgba(91,240,168,0.14) 60%, rgba(181,123,255,0) 100%); border-radius: 50%"></div>')
paths = "".join(f'<path d="M-80 {y} C 160 {y-40}, 320 {y+50}, 520 {y-10} S 860 {y+40}, 1040 {y-20}" class="ct" style="animation-delay: {i*0.12:.2f}s"></path>' for i,y in enumerate(range(70,560,46)))
CORD = (f'<svg width="960" height="540" viewBox="0 0 960 540" style="position: absolute; inset: 0" fill="none" stroke="#353B44" stroke-width="1.2"><g class="ctg">{paths}</g></svg>'
 '<svg width="960" height="540" viewBox="0 0 960 540" style="position: absolute; inset: 0"><path d="M0 540 L0 470 L90 430 L170 455 L260 395 L340 440 L430 385 L520 432 L600 400 L700 450 L790 410 L880 445 L960 420 L960 540 Z" fill="#2B3036"></path><path d="M240 410 L260 395 L280 408 Z M415 395 L430 385 L446 396 Z" fill="#4A5059"></path></svg>'
 '<div class="mist" style="position: absolute; left: -40%; top: 300px; width: 70%; height: 90px; border-radius: 50%; background: linear-gradient(90deg, rgba(243,241,236,0), rgba(243,241,236,0.07), rgba(243,241,236,0))"></div>'
 '<div class="mist m2" style="position: absolute; left: -40%; top: 150px; width: 55%; height: 70px; border-radius: 50%; background: linear-gradient(90deg, rgba(242,165,65,0), rgba(242,165,65,0.06), rgba(242,165,65,0))"></div>')
shards = "".join(f'<polygon points="{" ".join(f"{x+rnd.randint(-60,60)},{y+rnd.randint(-50,50)}" for _ in range(4))}" fill="#FFFFFF" fill-opacity="0.45" stroke="#BFD6E2" stroke-width="1"></polygon>' for x,y in [(90,120),(820,90),(700,470),(160,450),(480,40)])
snow = "".join(f'<circle cx="{rnd.randint(10,950)}" cy="0" r="{rnd.choice([1.5,2,2.6])}" class="sn" style="animation-duration: {rnd.uniform(9,18):.1f}s; animation-delay: -{rnd.uniform(0,18):.1f}s"></circle>' for _ in range(16))
GLACIAR = (f'<svg width="960" height="540" viewBox="0 0 960 540" style="position: absolute; inset: 0"><g class="floe">{shards}</g><g fill="#FFFFFF">{snow}</g></svg>'
 '<div class="glint" style="position: absolute; top: -20%; left: 0; width: 30%; height: 140%; background: linear-gradient(90deg, rgba(255,255,255,0), rgba(255,255,255,0.35), rgba(255,255,255,0))"></div>')

COVER = '<svg aria-hidden="true" width="100%" height="55%" viewBox="0 0 72 48" preserveAspectRatio="none" style="position: absolute; left: 0; bottom: 0"><path d="M0 48 L22 18 L34 32 L46 14 L72 48 Z" fill="#FFFFFF" opacity="0.16"></path><path d="M0 48 L14 36 L30 44 L52 30 L72 40 L72 48 Z" fill="#FFFFFF" opacity="0.12"></path></svg>'
SHEEN = '<div aria-hidden="true" class="sheen" style="position: absolute; top: 0; bottom: 0; left: 0; width: 40%; background: linear-gradient(90deg, rgba(255,255,255,0), rgba(255,255,255,0.45), rgba(255,255,255,0)); pointer-events: none"></div>'
LOGO = '<path d="M3 24 L12 9 L17 17 L21 12 L27 24 Z" fill="none" stroke="{{t.accent}}" stroke-width="2.4" stroke-linejoin="round"></path><path d="M5 6 Q15 1 25 6" fill="none" stroke="{{t.accent}}" stroke-width="1.6" stroke-linecap="round" opacity="0.7"></path>'
H = 'font-family: {{t.fdisp}}; font-weight: 800; font-stretch: {{t.hs}}; letter-spacing: {{t.ls}}'
BTN_A = 'border: 0; background: {{t.accent}}; color: {{t.accentInk}}; font-weight: 800'
BTN_O = 'border: 1px solid {{t.line}}; background: transparent; color: {{t.ink}}; font-weight: 600'
def hint(k, txt, wide=False):
    shape = 'padding: 1px 7px; border-radius: 6px' if wide else 'width: 20px; height: 20px; border-radius: 10px; display: inline-flex; align-items: center; justify-content: center'
    return f'<span style="display: flex; align-items: center; gap: 6px"><span style="{shape}; border: 1px solid {{{{t.line}}}}; font-weight: 700; color: {{{{t.ink}}}}">{k}</span>{txt}</span>'

HEADER = '''<div style="display: flex; align-items: center; gap: 20px">
  <div style="display: flex; align-items: center; gap: 10px"><svg width="28" height="28" viewBox="0 0 30 30" aria-hidden="true">@@LOGO@@</svg><span style="@@H@@; font-size: 22px">Austral</span></div>
  <div style="display: flex; gap: 4px; padding: 4px; border-radius: 12px; background: {{t.surface2}}">
    <button type="button" onClick="{{goLibrary}}" style="height: 36px; padding: 0 16px; border-radius: 9px; border: 0; background: {{tabLibBg}}; color: {{tabLibFg}}; font-size: 14px; font-weight: 700">Biblioteca</button>
    <button type="button" onClick="{{goSettings}}" style="height: 36px; padding: 0 16px; border-radius: 9px; border: 0; background: {{tabSetBg}}; color: {{tabSetFg}}; font-size: 14px; font-weight: 700">Ajustes</button>
  </div>
  <div style="flex: 1"></div>
  @@RIGHT@@
</div>'''

VIEWSW = '''<div role="group" aria-label="Forma de ver los juegos" style="display: flex; gap: 4px; padding: 4px; border-radius: 12px; background: {{t.surface2}}">
  <sc-for list="{{views}}" as="v" hint-placeholder-count="3">
    <button type="button" onClick="{{v.pick}}" aria-pressed="{{v.pressed}}" aria-label="{{v.label}}" title="{{v.label}}" style="width: 44px; height: 36px; border-radius: 9px; border: 0; background: {{v.bg}}; color: {{v.fg}}; display: flex; align-items: center; justify-content: center">
      <sc-if value="{{v.isGrid}}" hint-placeholder-val="{{ true }}"><svg width="18" height="18" viewBox="0 0 18 18" aria-hidden="true" fill="currentColor"><rect x="1" y="1" width="7" height="7" rx="2"></rect><rect x="10" y="1" width="7" height="7" rx="2"></rect><rect x="1" y="10" width="7" height="7" rx="2"></rect><rect x="10" y="10" width="7" height="7" rx="2"></rect></svg></sc-if>
      <sc-if value="{{v.isList}}" hint-placeholder-val="{{ false }}"><svg width="18" height="18" viewBox="0 0 18 18" aria-hidden="true" fill="currentColor"><rect x="1" y="2" width="4" height="4" rx="1"></rect><rect x="7" y="3" width="10" height="2" rx="1"></rect><rect x="1" y="7" width="4" height="4" rx="1"></rect><rect x="7" y="8" width="10" height="2" rx="1"></rect><rect x="1" y="12" width="4" height="4" rx="1"></rect><rect x="7" y="13" width="10" height="2" rx="1"></rect></svg></sc-if>
      <sc-if value="{{v.isShelf}}" hint-placeholder-val="{{ false }}"><svg width="18" height="18" viewBox="0 0 18 18" aria-hidden="true" fill="currentColor"><rect x="5" y="2" width="8" height="14" rx="2"></rect><rect x="0" y="5" width="4" height="8" rx="1" opacity="0.6"></rect><rect x="14" y="5" width="4" height="8" rx="1" opacity="0.6"></rect></svg></sc-if>
    </button>
  </sc-for>
</div>'''

PLAYBTNS = '''<div style="display: flex; gap: 12px">
  <button type="button" onClick="{{play}}" style="height: 48px; padding: 0 30px; border-radius: 24px; @@BTN_A@@; font-size: 16px">Jugar</button>
  <button type="button" onClick="{{goGame}}" style="height: 48px; padding: 0 22px; border-radius: 24px; @@BTN_O@@; font-size: 15px">Ficha del juego</button>
</div>'''

T = r'''<!doctype html>
<html lang="es">
<head>
<meta charset="utf-8">
<title>Austral · Prototipo completo</title>
<script src="./support.js"></script>
</head>
<body>
<x-dc>
<helmet>
<link rel="preconnect" href="https://fonts.googleapis.com">
<link href="https://fonts.googleapis.com/css2?family=Archivo:wdth,wght@62..125,400;62..125,600;62..125,800&family=Bricolage+Grotesque:opsz,wght@12..96,400;12..96,600;12..96,800&family=Manrope:wght@400;600;700&family=Syne:wght@600;800&display=swap" rel="stylesheet">
<style>
body{margin:0;background:#E9EDF2}
button{font-family:inherit;cursor:pointer}
button:focus-visible{outline:2px solid currentColor;outline-offset:3px}
.aurora{animation:drift 26s ease-in-out infinite alternate}.aurora2{animation:drift2 38s ease-in-out infinite alternate}
@keyframes drift{from{transform:translateX(-12%) scaleY(1)}to{transform:translateX(12%) scaleY(1.25)}}
@keyframes drift2{from{transform:translateX(10%) scaleY(1.2)}to{transform:translateX(-10%) scaleY(.9)}}
.tw{animation:tw 4s ease-in-out infinite alternate;opacity:.25}@keyframes tw{to{opacity:.9}}
.ct{stroke-dasharray:1600;stroke-dashoffset:1600;animation:dr 2.4s ease-out forwards}@keyframes dr{to{stroke-dashoffset:0}}
.ctg{animation:sway 60s ease-in-out infinite alternate}@keyframes sway{from{transform:translateX(-40px)}to{transform:translateX(40px)}}
.mist{animation:mist 48s linear infinite}.m2{animation-duration:70s;animation-delay:-30s}@keyframes mist{from{transform:translateX(0)}to{transform:translateX(260%)}}
.floe{animation:floe 40s ease-in-out infinite alternate}@keyframes floe{from{transform:translate(-24px,8px)}to{transform:translate(24px,-8px)}}
.sn{animation:snow 12s linear infinite;opacity:.9}@keyframes snow{from{transform:translate(0,-20px)}to{transform:translate(30px,580px)}}
.glint{animation:glint 18s ease-in-out infinite}@keyframes glint{0%,60%{transform:translateX(-120%) skewX(-20deg)}100%{transform:translateX(420%) skewX(-20deg)}}
.sheen{animation:sheen 5.5s ease-in-out infinite}@keyframes sheen{0%,70%{transform:translateX(-160%) skewX(-18deg)}100%{transform:translateX(260%) skewX(-18deg)}}
.logo-draw path{stroke-dasharray:90;stroke-dashoffset:90;animation:dr 1.3s ease-out forwards}.logo-draw path+path{animation-delay:.6s}
.fade{opacity:0;animation:fade .7s ease-out forwards}@keyframes fade{from{opacity:0;transform:translateY(8px)}to{opacity:1;transform:none}}
.pop{transition:transform .22s cubic-bezier(.2,.8,.2,1),box-shadow .22s}.slide{transition:transform .35s cubic-bezier(.2,.8,.2,1)}
.win-in{animation:win .22s cubic-bezier(.2,.8,.2,1)}@keyframes win{from{opacity:0;transform:translate(-50%,-46%) scale(.97)}to{opacity:1;transform:translate(-50%,-50%)}}
.panel-in{animation:pin .25s cubic-bezier(.2,.8,.2,1)}@keyframes pin{from{transform:translateX(40px);opacity:0}to{transform:none;opacity:1}}
.lvl-reduced .amb{display:none}
.lvl-off *{animation:none!important;transition:none!important}.lvl-off .amb{display:none}.lvl-off .fade{opacity:1}.lvl-off .logo-draw path{stroke-dashoffset:0}
@media (prefers-reduced-motion:reduce){*{animation:none!important;transition:none!important}.amb{display:none}.fade{opacity:1}.logo-draw path{stroke-dashoffset:0}}
</style>
</helmet>
<div class="{{animClass}}" style="width: 1040px; height: 640px; box-sizing: border-box; padding: 40px; display: flex; flex-direction: column; align-items: center; gap: 12px; background: #E9EDF2; font-family: {{t.fbody}}">
  <div style="width: 960px; font-size: 14px; font-weight: 600; color: #3B4652">Austral en la Odin 2 Portal, tema {{t.name}}</div>
  <div style="width: 960px; height: 540px; border-radius: 18px; background: {{t.bg}}; outline: 10px solid #05070A; overflow: hidden; position: relative; color: {{t.ink}}">
    <div class="amb" aria-hidden="true" style="position: absolute; inset: 0; pointer-events: none">
      <sc-if value="{{isAurora}}" hint-placeholder-val="{{ true }}">@@AURORA@@</sc-if>
      <sc-if value="{{isGlaciar}}" hint-placeholder-val="{{ false }}">@@GLACIAR@@</sc-if>
      <sc-if value="{{isCord}}" hint-placeholder-val="{{ false }}">@@CORD@@</sc-if>
    </div>
    <div style="position: absolute; inset: 0; z-index: 1">

<sc-if value="{{isIntro}}" hint-placeholder-val="{{ true }}">
  <div style="height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 16px">
    <svg class="logo-draw" width="112" height="112" viewBox="0 0 30 30" aria-hidden="true">@@LOGO@@</svg>
    <span class="fade" style="animation-delay: 1.1s; @@H@@; font-size: 60px; line-height: 1">Austral</span>
    <span class="fade" style="animation-delay: 1.5s; font-size: 17px; color: {{t.muted}}">Cada juego de Switch, en su mejor versión posible en tu Android</span>
    <button type="button" class="fade" onClick="{{introNext}}" style="animation-delay: 2s; margin-top: 18px; height: 52px; padding: 0 36px; border-radius: 26px; @@BTN_A@@; font-size: 17px">Empezar</button>
    <span class="fade" style="animation-delay: 2.2s; font-size: 13px; color: {{t.muted}}">o pulsa A</span>
  </div>
</sc-if>

<sc-if value="{{isWelcome}}" hint-placeholder-val="{{ false }}">
  <div style="height: 100%; box-sizing: border-box; padding: 40px 56px; display: flex; flex-direction: column; justify-content: center; gap: 20px">
    <h1 style="margin: 0; @@H@@; font-size: 38px">Bienvenido a Austral</h1>
    <p style="margin: 0; font-size: 16px; color: {{t.muted}}; max-width: 620px; line-height: 1.5">Para jugar necesitas las llaves y el firmware de tu propia consola. ¿Ya usas otro emulador de Switch?</p>
    <div style="display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 16px; max-width: 780px">
      <button type="button" class="pop" onClick="{{goImport}}" style="text-align: left; padding: 22px; border-radius: 16px; border: 2px solid {{t.accent}}; background: {{t.surface}}; color: {{t.ink}}; display: flex; flex-direction: column; gap: 8px">
        <span style="font-size: 13px; font-weight: 700; color: {{t.accent}}">Recomendado</span>
        <span style="font-size: 19px; font-weight: 700">Traer mis datos desde Eden o Lemon</span>
        <span style="font-size: 14px; color: {{t.muted}}; line-height: 1.45">Llaves, firmware, partidas guardadas y ajustes en un solo paso.</span>
      </button>
      <button type="button" class="pop" onClick="{{goSteps}}" style="text-align: left; padding: 22px; border-radius: 16px; border: 1px solid {{t.line}}; background: {{t.surface}}; color: {{t.ink}}; display: flex; flex-direction: column; gap: 8px">
        <span style="font-size: 13px; font-weight: 700; color: {{t.muted}}">Empezar de cero</span>
        <span style="font-size: 19px; font-weight: 700">Cargar mis archivos uno por uno</span>
        <span style="font-size: 14px; color: {{t.muted}}; line-height: 1.45">Llaves, firmware y carpeta de juegos, con ayuda en cada paso.</span>
      </button>
    </div>
  </div>
</sc-if>

<sc-if value="{{isImport}}" hint-placeholder-val="{{ false }}">
  <div class="panel-in" style="height: 100%; box-sizing: border-box; padding: 40px 56px; display: flex; flex-direction: column; gap: 18px">
    <h1 style="margin: 0; @@H@@; font-size: 30px">Traer tus datos</h1>
    <div style="display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 6px; width: 380px; padding: 5px; border-radius: 14px; background: {{t.surface2}}">
      <sc-for list="{{sources}}" as="s" hint-placeholder-count="2">
        <button type="button" onClick="{{s.pick}}" aria-pressed="{{s.pressed}}" style="height: 42px; border-radius: 10px; border: 0; background: {{s.bg}}; color: {{s.fg}}; font-size: 15px; font-weight: 700">{{s.label}}</button>
      </sc-for>
    </div>
    <ol style="margin: 0; padding-left: 22px; display: flex; flex-direction: column; gap: 10px; font-size: 16px; line-height: 1.5">
      <li>Abre {{src}} y entra a Ajustes, después a User data.</li>
      <li>Toca Exportar y guarda el archivo .zip en un lugar fácil, como Descargas.</li>
      <li>Vuelve aquí y elige ese archivo.</li>
    </ol>
    <p style="margin: 0; font-size: 14px; color: {{t.muted}}; max-width: 640px; line-height: 1.5">Android no deja que una app lea las carpetas privadas de otra, por eso exportas desde {{src}}. Tus datos no salen de la consola.</p>
    <div style="display: flex; gap: 12px; margin-top: auto">
      <button type="button" onClick="{{startImport}}" style="height: 52px; padding: 0 28px; border-radius: 26px; @@BTN_A@@; font-size: 16px">Elegir el archivo .zip</button>
      <button type="button" onClick="{{goWelcome}}" style="height: 52px; padding: 0 22px; border-radius: 26px; @@BTN_O@@; font-size: 15px">Volver</button>
    </div>
  </div>
</sc-if>

<sc-if value="{{isImporting}}" hint-placeholder-val="{{ false }}">
  <div style="height: 100%; box-sizing: border-box; padding: 40px 56px; display: flex; flex-direction: column; justify-content: center; gap: 18px; max-width: 700px">
    <h1 style="margin: 0; @@H@@; font-size: 30px">Importando desde {{src}}</h1>
    <div style="height: 10px; border-radius: 5px; background: {{t.surface2}}; overflow: hidden"><div style="width: 70%; height: 100%; background: {{t.accent}}"></div></div>
    <div style="display: flex; flex-direction: column; gap: 8px; font-size: 16px">
      <span>✓ Llaves</span><span>✓ Firmware</span>
      <span style="color: {{t.accent}}; font-weight: 700">Partidas guardadas…</span>
      <span style="color: {{t.muted}}">Ajustes y mods</span>
    </div>
    <button type="button" onClick="{{goLibrary}}" style="align-self: flex-start; height: 44px; padding: 0 20px; border-radius: 22px; @@BTN_O@@; font-size: 14px">Terminar (simulado)</button>
  </div>
</sc-if>

<sc-if value="{{isSteps}}" hint-placeholder-val="{{ false }}">
  <div class="panel-in" style="height: 100%; box-sizing: border-box; padding: 36px 56px; display: flex; flex-direction: column; gap: 14px">
    <h1 style="margin: 0; @@H@@; font-size: 30px">Tres pasos y a jugar</h1>
    <sc-for list="{{steps}}" as="st" hint-placeholder-count="3">
      <div style="display: flex; align-items: center; gap: 16px; padding: 14px 18px; border-radius: 14px; background: {{t.surface}}; border: 1px solid {{st.border}}">
        <span style="width: 32px; height: 32px; flex: none; border-radius: 16px; background: {{st.dotBg}}; color: {{st.dotFg}}; display: flex; align-items: center; justify-content: center; font-weight: 800; font-size: 14px">{{st.mark}}</span>
        <div style="display: flex; flex-direction: column; gap: 3px; flex: 1; min-width: 0">
          <span style="font-size: 16px; font-weight: 700">{{st.title}}</span>
          <span style="font-size: 14px; color: {{st.noteColor}}; line-height: 1.4">{{st.note}}</span>
        </div>
        <button type="button" onClick="{{st.act}}" style="height: 44px; padding: 0 18px; border-radius: 22px; @@BTN_O@@; font-size: 14px">{{st.button}}</button>
      </div>
    </sc-for>
    <div style="display: flex; gap: 12px; margin-top: auto">
      <button type="button" onClick="{{goWelcome}}" style="height: 48px; padding: 0 22px; border-radius: 24px; @@BTN_O@@; font-size: 15px">Volver</button>
      <sc-if value="{{allDone}}" hint-placeholder-val="{{ false }}"><button type="button" onClick="{{goLibrary}}" style="height: 48px; padding: 0 28px; border-radius: 24px; @@BTN_A@@; font-size: 16px">Ir a la biblioteca</button></sc-if>
    </div>
  </div>
</sc-if>

<sc-if value="{{isLibrary}}" hint-placeholder-val="{{ false }}">
  <div style="height: 100%; box-sizing: border-box; padding: 22px 32px 14px; display: flex; flex-direction: column; gap: 16px">
    @@HEADER_LIB@@
    <sc-if value="{{isGrid}}" hint-placeholder-val="{{ true }}">
      <div style="display: flex; flex-direction: column; gap: 14px; flex: 1; min-height: 0">
        <div style="display: flex; align-items: baseline; gap: 14px">
          <span style="@@H@@; font-size: 24px">{{sel.title}}</span>
          <span style="font-size: 14px; font-weight: 700; padding: 3px 10px; border-radius: 10px; background: {{sel.sbg}}; color: {{sel.sfg}}">{{sel.status}}</span>
        </div>
        <div style="display: grid; grid-template-columns: repeat(8, minmax(0, 1fr)); gap: 14px; align-items: end; padding-top: 14px">
          <sc-for list="{{games}}" as="g" hint-placeholder-count="8">
            <button type="button" onClick="{{g.pick}}" aria-label="{{g.title}}" class="pop" style="position: relative; height: 150px; border-radius: 10px; border: 0; padding: 0; background: {{g.color}}; overflow: hidden; transform: {{g.scale}}; box-shadow: {{g.ring}}">@@COVER@@<span style="position: absolute; left: 8px; top: 8px; width: 9px; height: 9px; border-radius: 5px; background: {{g.sbg}}; box-shadow: 0 0 0 2px rgba(0,0,0,0.25)"></span><sc-if value="{{g.on}}" hint-placeholder-val="{{ false }}">@@SHEEN@@</sc-if></button>
          </sc-for>
        </div>
        <div style="display: flex; gap: 22px; font-size: 14px; color: {{t.muted}}"><span>Jugado {{sel.hours}}</span><span>Última vez: {{sel.last}}</span><span>Perfil Austral listo para tu equipo</span></div>
        <div style="margin-top: auto">@@PLAYBTNS@@</div>
      </div>
    </sc-if>
    <sc-if value="{{isList}}" hint-placeholder-val="{{ false }}">
      <div style="display: flex; flex-direction: column; gap: 6px; flex: 1; min-height: 0">
        <div style="display: grid; grid-template-columns: 52px minmax(0, 1fr) 150px 100px 140px; gap: 14px; padding: 0 12px; font-size: 13px; color: {{t.muted}}; font-weight: 700"><span></span><span>Juego</span><span>En tu equipo</span><span>Jugado</span><span>Última vez</span></div>
        <sc-for list="{{rows}}" as="g" hint-placeholder-count="6">
          <button type="button" onClick="{{g.pick}}" onDoubleClick="{{g.open}}" class="pop" style="display: grid; grid-template-columns: 52px minmax(0, 1fr) 150px 100px 140px; gap: 14px; align-items: center; height: 52px; padding: 0 12px; border-radius: 12px; border: 0; background: {{g.rowBg}}; color: {{t.ink}}; text-align: left; box-shadow: {{g.rowRing}}">
            <span style="width: 32px; height: 42px; border-radius: 6px; background: {{g.color}}; display: block"></span>
            <span style="font-size: 15px; font-weight: 700; white-space: nowrap; overflow: hidden; text-overflow: ellipsis">{{g.title}}</span>
            <span style="justify-self: start; font-size: 13px; font-weight: 700; padding: 3px 10px; border-radius: 10px; background: {{g.sbg}}; color: {{g.sfg}}">{{g.status}}</span>
            <span style="font-size: 14px; color: {{t.muted}}">{{g.hours}}</span>
            <span style="font-size: 14px; color: {{t.muted}}">{{g.last}}</span>
          </button>
        </sc-for>
      </div>
    </sc-if>
    <sc-if value="{{isShelf}}" hint-placeholder-val="{{ false }}">
      <div style="display: flex; flex-direction: column; gap: 14px; flex: 1; min-height: 0">
        <div style="display: flex; gap: 28px; align-items: center; flex: 1">
          <div style="position: relative; width: 186px; height: 250px; flex: none; border-radius: 14px; background: {{sel.color}}; overflow: hidden; box-shadow: 0 0 0 3px {{t.ring}}">@@COVER@@@@SHEEN@@</div>
          <div style="display: flex; flex-direction: column; gap: 12px; min-width: 0">
            <span style="align-self: flex-start; font-size: 14px; font-weight: 700; padding: 3px 10px; border-radius: 10px; background: {{sel.sbg}}; color: {{sel.sfg}}">{{sel.status}}</span>
            <span style="@@H@@; font-size: 36px; line-height: 1.05">{{sel.title}}</span>
            <span style="font-size: 15px; color: {{t.muted}}">Jugado {{sel.hours}}. Última vez: {{sel.last}}</span>
            <div style="margin-top: 6px">@@PLAYBTNS@@</div>
          </div>
        </div>
        <div style="display: flex; align-items: center; gap: 10px">
          <button type="button" onClick="{{prev}}" aria-label="Juego anterior" style="width: 44px; height: 44px; flex: none; border-radius: 22px; @@BTN_O@@; font-size: 18px">‹</button>
          <div style="flex: 1; overflow: hidden; height: 92px"><div class="slide" style="display: flex; gap: 12px; transform: {{shelfShift}}">
            <sc-for list="{{games}}" as="g" hint-placeholder-count="8"><button type="button" onClick="{{g.pick}}" aria-label="{{g.title}}" class="pop" style="position: relative; width: 66px; height: 88px; flex: none; border-radius: 8px; border: 0; padding: 0; background: {{g.color}}; overflow: hidden; opacity: {{g.dim}}; box-shadow: {{g.ring}}">@@COVER@@</button></sc-for>
          </div></div>
          <button type="button" onClick="{{next}}" aria-label="Juego siguiente" style="width: 44px; height: 44px; flex: none; border-radius: 22px; @@BTN_O@@; font-size: 18px">›</button>
        </div>
      </div>
    </sc-if>
    <div style="display: flex; gap: 18px; font-size: 13px; color: {{t.muted}}; align-items: center">@@HINTS_LIB@@</div>
  </div>
</sc-if>

<sc-if value="{{showGame}}" hint-placeholder-val="{{ false }}">
  <div class="panel-in" style="height: 100%; box-sizing: border-box; padding: 26px 36px; display: flex; gap: 32px">
    <div style="width: 220px; flex: none; display: flex; flex-direction: column; gap: 14px">
      <button type="button" onClick="{{goLibrary}}" style="align-self: flex-start; height: 40px; padding: 0 16px; border-radius: 20px; @@BTN_O@@; font-size: 14px">‹ Biblioteca</button>
      <div style="position: relative; width: 220px; height: 296px; border-radius: 14px; background: {{sel.color}}; overflow: hidden; box-shadow: 0 0 0 3px {{t.ring}}">@@COVER@@@@SHEEN@@</div>
    </div>
    <div style="display: flex; flex-direction: column; gap: 14px; flex: 1; min-width: 0; padding-top: 46px">
      <span style="align-self: flex-start; font-size: 14px; font-weight: 700; padding: 3px 10px; border-radius: 10px; background: {{sel.sbg}}; color: {{sel.sfg}}">{{sel.status}}</span>
      <h1 style="margin: 0; @@H@@; font-size: 34px; line-height: 1.05">{{sel.title}}</h1>
      <div style="display: flex; flex-direction: column; gap: 8px">
        <span style="font-size: 14px; font-weight: 700; color: {{t.muted}}">Perfil Austral para tu Snapdragon 8 Gen 2</span>
        <div style="display: flex; flex-wrap: wrap; gap: 8px">
          <span style="font-size: 13px; padding: 7px 12px; border-radius: 10px; background: {{t.surface}}">Resolución 1.5x</span>
          <span style="font-size: 13px; padding: 7px 12px; border-radius: 10px; background: {{t.surface}}">Objetivo 60 FPS</span>
          <span style="font-size: 13px; padding: 7px 12px; border-radius: 10px; background: {{t.surface}}">Sombreadores asíncronos</span>
          <span style="font-size: 13px; padding: 7px 12px; border-radius: 10px; background: {{t.surface}}">Driver Turnip recomendado</span>
        </div>
      </div>
      <div style="display: flex; gap: 12px; align-items: flex-start; padding: 12px 14px; border-radius: 12px; background: {{t.surface}}; border-left: 4px solid {{rec.color}}">
        <span style="font-size: 14px; line-height: 1.45"><b>{{rec.title}}</b> {{rec.why}}</span>
      </div>
      <div style="display: flex; gap: 12px; margin-top: auto">
        <button type="button" onClick="{{play}}" style="height: 52px; padding: 0 34px; border-radius: 26px; @@BTN_A@@; font-size: 17px">Jugar {{runLabel}}</button>
        <button type="button" onClick="{{goGameSettings}}" style="height: 52px; padding: 0 22px; border-radius: 26px; @@BTN_O@@; font-size: 15px">Ajustes de este juego</button>
      </div>
    </div>
  </div>
</sc-if>


<sc-if value="{{isGameSettings}}" hint-placeholder-val="{{ false }}">
  <div style="position: absolute; inset: 0; background: {{t.veil}}; backdrop-filter: blur(10px); -webkit-backdrop-filter: blur(10px)"></div>
  <div role="dialog" aria-modal="true" aria-label="Ajustes de {{sel.title}}" class="win-in" style="position: absolute; left: 50%; top: 50%; width: 660px; transform: translate(-50%, -50%); box-sizing: border-box; padding: 18px 20px; border-radius: 18px; background: {{t.bg}}; border: 1px solid {{t.line}}; box-shadow: 0 24px 60px rgba(0,0,0,0.35); display: flex; flex-direction: column; gap: 12px">
    <div style="display: flex; align-items: center; gap: 12px">
      <span style="width: 30px; height: 40px; flex: none; border-radius: 6px; background: {{sel.color}}"></span>
      <div style="display: flex; flex-direction: column; flex: 1; min-width: 0"><span style="font-size: 12px; color: {{t.muted}}">Ajustes de este juego</span><span style="@@H@@; font-size: 19px; white-space: nowrap; overflow: hidden; text-overflow: ellipsis">{{sel.title}}</span></div>
      <button type="button" onClick="{{goGame}}" aria-label="Cerrar" style="width: 40px; height: 40px; flex: none; border-radius: 20px; @@BTN_O@@; font-size: 18px">×</button>
    </div>
    <div style="display: flex; gap: 14px; align-items: center; padding: 12px; border-radius: 14px; background: {{t.surface}}; border-left: 4px solid {{rec.color}}">
      <div style="display: flex; flex-direction: column; gap: 6px; flex: 1; min-width: 0">
        <span style="font-size: 14px; line-height: 1.4"><b>{{rec.title}}</b> {{rec.why}}</span>
        <span style="font-size: 12px; color: {{t.muted}}">Emulado {{cmp.emu}}, port nativo {{cmp.nat}}</span>
      </div>
      <div style="display: flex; flex-direction: column; gap: 6px; align-items: stretch; flex: none">
        <div style="display: grid; grid-template-columns: repeat(2, minmax(0, 1fr)); gap: 3px; padding: 3px; border-radius: 10px; background: {{t.surface2}}">
          <sc-for list="{{runOpts}}" as="o" hint-placeholder-count="2"><button type="button" onClick="{{o.pick}}" aria-pressed="{{o.pressed}}" style="height: 32px; padding: 0 10px; border-radius: 8px; border: 0; background: {{o.bg}}; color: {{o.fg}}; font-size: 13px; font-weight: 700; opacity: {{o.op}}">{{o.label}}</button></sc-for>
        </div>
        <sc-if value="{{canNative}}" hint-placeholder-val="{{ false }}"><button type="button" onClick="{{startConvert}}" style="height: 34px; border-radius: 17px; @@BTN_A@@; font-size: 13px">Crear port nativo</button></sc-if>
      </div>
    </div>
    <div style="display: flex; flex-direction: column; gap: 4px">
      <sc-for list="{{rowsGame}}" as="r" hint-placeholder-count="6">
        <div title="{{r.desc}}" style="display: flex; align-items: center; gap: 12px; height: 44px; padding: 0 12px; border-radius: 10px; background: {{t.surface}}; opacity: {{r.op}}">
          <span style="font-size: 14px; font-weight: 700; flex: 1; min-width: 0">{{r.label}}</span>
          <sc-if value="{{r.isSeg}}" hint-placeholder-val="{{ true }}">
            <div style="display: flex; gap: 3px; padding: 3px; border-radius: 9px; background: {{t.surface2}}">
              <sc-for list="{{r.options}}" as="o" hint-placeholder-count="3"><button type="button" onClick="{{o.pick}}" aria-pressed="{{o.pressed}}" style="height: 30px; padding: 0 11px; border-radius: 7px; border: 0; background: {{o.bg}}; color: {{o.fg}}; font-size: 13px; font-weight: 700">{{o.label}}</button></sc-for>
            </div>
          </sc-if>
          <sc-if value="{{r.isToggle}}" hint-placeholder-val="{{ false }}">
            <button type="button" onClick="{{r.flip}}" aria-pressed="{{r.pressed}}" aria-label="{{r.label}}" style="width: 44px; height: 26px; flex: none; border-radius: 13px; border: 0; background: {{r.track}}; display: flex; justify-content: {{r.side}}; align-items: center; padding: 0 3px"><span style="width: 20px; height: 20px; border-radius: 10px; background: #FFFFFF"></span></button>
          </sc-if>
        </div>
      </sc-for>
    </div>
    <span style="font-size: 12px; color: {{t.muted}}">{{cfgNote}}</span>
  </div>
</sc-if>

<sc-if value="{{isConvert}}" hint-placeholder-val="{{ false }}">
  <div class="panel-in" style="height: 100%; box-sizing: border-box; padding: 40px 64px; display: flex; flex-direction: column; justify-content: center; gap: 20px">
    <span style="font-size: 14px; font-weight: 700; color: {{t.accent}}">Port nativo</span>
    <h1 style="margin: 0; @@H@@; font-size: 32px">Creando el port de {{sel.title}}</h1>
    <div style="height: 10px; border-radius: 5px; background: {{t.surface2}}; overflow: hidden"><div style="width: 64%; height: 100%; background: {{t.accent}}"></div></div>
    <div style="display: flex; flex-direction: column; gap: 8px; font-size: 16px">
      <span>✓ Leyendo el juego de tu consola</span><span>✓ Reescribiendo el código para tu procesador</span>
      <span style="color: {{t.accent}}; font-weight: 700">Traduciendo sombreadores para Vulkan…</span><span style="color: {{t.muted}}">Armando la versión nativa</span>
    </div>
    <p style="margin: 0; font-size: 14px; color: {{t.muted}}; line-height: 1.5; max-width: 640px">Se hace una sola vez y puede tardar varios minutos. Usa el juego y las llaves de tu consola; no se descarga nada del juego.</p>
    <button type="button" onClick="{{finishConvert}}" style="align-self: flex-start; height: 44px; padding: 0 20px; border-radius: 22px; @@BTN_O@@; font-size: 14px">Terminar (simulado)</button>
  </div>
</sc-if>

<sc-if value="{{isPlay}}" hint-placeholder-val="{{ false }}">
  <div style="position: absolute; inset: 0; background: #0D1620">
    <svg width="960" height="540" viewBox="0 0 960 540" aria-hidden="true" style="position: absolute; inset: 0"><path d="M0 540 L180 300 L300 420 L470 220 L640 400 L760 290 L960 540 Z" fill="#16303B"></path><path d="M0 540 L240 400 L420 470 L600 380 L960 540 Z" fill="#1F4250"></path></svg>
    <sc-if value="{{showFps}}" hint-placeholder-val="{{ true }}"><div style="position: absolute; left: 18px; top: 16px; font-size: 13px; font-weight: 700; padding: 6px 12px; border-radius: 12px; background: rgba(5,7,10,0.7); color: #E8EEF5">{{playFps}}</div></sc-if>
    <div style="position: absolute; left: 50%; top: 50%; transform: translate(-50%, -50%); font-size: 14px; color: #93A1B3">[ aquí corre el juego ]</div>
    <button type="button" onClick="{{toggleMenu}}" style="position: absolute; right: 18px; top: 14px; height: 44px; padding: 0 18px; border-radius: 22px; border: 0; background: rgba(5,7,10,0.75); color: #E8EEF5; font-size: 14px; font-weight: 600">Menú rápido</button>
    <sc-if value="{{menuOpen}}" hint-placeholder-val="{{ false }}">
      <div class="panel-in" style="position: absolute; right: 0; top: 0; bottom: 0; width: 310px; box-sizing: border-box; padding: 24px; background: {{t.bg}}; color: {{t.ink}}; border-left: 1px solid {{t.line}}; display: flex; flex-direction: column; gap: 10px">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 6px"><span style="@@H@@; font-size: 21px">Menú rápido</span><button type="button" onClick="{{toggleMenu}}" aria-label="Cerrar menú" style="width: 44px; height: 44px; border-radius: 22px; @@BTN_O@@; font-size: 18px">×</button></div>
        <button type="button" style="height: 48px; border-radius: 12px; border: 0; background: {{t.surface}}; color: {{t.ink}}; font-size: 15px; text-align: left; padding: 0 16px">Guardar estado</button>
        <button type="button" style="height: 48px; border-radius: 12px; border: 0; background: {{t.surface}}; color: {{t.ink}}; font-size: 15px; text-align: left; padding: 0 16px">Cargar estado</button>
        <button type="button" style="height: 48px; border-radius: 12px; border: 0; background: {{t.surface}}; color: {{t.ink}}; font-size: 15px; text-align: left; padding: 0 16px">Trucos</button>
        <button type="button" onClick="{{goGameSettings}}" style="height: 48px; border-radius: 12px; border: 0; background: {{t.surface}}; color: {{t.ink}}; font-size: 15px; text-align: left; padding: 0 16px">Ajustes de este juego</button>
        <div style="flex: 1"></div>
        <button type="button" onClick="{{goLibrary}}" style="height: 48px; border-radius: 12px; @@BTN_O@@; font-size: 15px">Salir a la biblioteca</button>
      </div>
    </sc-if>
  </div>
</sc-if>

<sc-if value="{{isSettings}}" hint-placeholder-val="{{ false }}">
  <div style="height: 100%; box-sizing: border-box; padding: 22px 32px 14px; display: flex; flex-direction: column; gap: 16px">
    @@HEADER_SET@@
    <div style="display: flex; gap: 22px; flex: 1; min-height: 0">
      <nav aria-label="Categorías de ajustes" style="width: 190px; flex: none; display: flex; flex-direction: column; gap: 4px">
        <sc-for list="{{cats}}" as="c" hint-placeholder-count="8">
          <button type="button" onClick="{{c.pick}}" aria-current="{{c.current}}" class="pop" style="height: 40px; padding: 0 14px; border-radius: 10px; border: 0; background: {{c.bg}}; color: {{c.fg}}; font-size: 15px; font-weight: 700; text-align: left">{{c.label}}</button>
        </sc-for>
      </nav>
      <div class="panel-in" style="flex: 1; min-width: 0; display: flex; flex-direction: column; gap: 8px; overflow: hidden">
        <span style="@@H@@; font-size: 24px; margin-bottom: 4px">{{catTitle}}</span>
        <sc-for list="{{rowsSet}}" as="r" hint-placeholder-count="4">
          <div style="display: flex; align-items: center; gap: 14px; padding: 9px 14px; border-radius: 12px; background: {{t.surface}}; opacity: {{r.op}}">
            <div style="display: flex; flex-direction: column; gap: 2px; flex: 1; min-width: 0">
              <span style="font-size: 15px; font-weight: 700">{{r.label}}</span>
              <span style="font-size: 13px; color: {{t.muted}}; line-height: 1.35">{{r.desc}}</span>
            </div>
            <sc-if value="{{r.isSeg}}" hint-placeholder-val="{{ true }}">
              <div style="display: flex; gap: 3px; padding: 3px; border-radius: 10px; background: {{t.surface2}}">
                <sc-for list="{{r.options}}" as="o" hint-placeholder-count="3"><button type="button" onClick="{{o.pick}}" aria-pressed="{{o.pressed}}" style="height: 34px; padding: 0 12px; border-radius: 8px; border: 0; background: {{o.bg}}; color: {{o.fg}}; font-size: 13px; font-weight: 700">{{o.label}}</button></sc-for>
              </div>
            </sc-if>
            <sc-if value="{{r.isToggle}}" hint-placeholder-val="{{ false }}">
              <button type="button" onClick="{{r.flip}}" aria-pressed="{{r.pressed}}" aria-label="{{r.label}}" style="width: 48px; height: 28px; flex: none; border-radius: 14px; border: 0; background: {{r.track}}; display: flex; justify-content: {{r.side}}; align-items: center; padding: 0 4px"><span style="width: 20px; height: 20px; border-radius: 10px; background: #FFFFFF"></span></button>
            </sc-if>
            <sc-if value="{{r.isInfo}}" hint-placeholder-val="{{ false }}"><span style="font-size: 14px; font-weight: 700; color: {{t.ink}}">{{r.value}}</span></sc-if>
            <sc-if value="{{r.isButton}}" hint-placeholder-val="{{ false }}"><button type="button" onClick="{{r.act}}" style="height: 38px; padding: 0 16px; border-radius: 19px; @@BTN_O@@; font-size: 13px">{{r.value}}</button></sc-if>
          </div>
        </sc-for>
      </div>
    </div>
    <div style="display: flex; gap: 18px; font-size: 13px; color: {{t.muted}}; align-items: center">@@HINTS_SET@@</div>
  </div>
</sc-if>

    </div>
  </div>
</div>
</x-dc>
<script type="text/x-dc" data-dc-script data-props='{"tema":{"editor":"enum","options":["Aurora","Glaciar","Cordillera"],"default":"Aurora"},"$preview":{"width":1040,"height":640}}'>
class Component extends DCLogic {
  constructor(props) {
    super(props);
    this.state = { screen: 'intro', theme: null, anim: 'full', view: 'grid', focus: 0, src: 'Eden', menu: false, cat: 'apariencia',
      done: { keys: false, fw: false, games: false }, keysError: false, extras: { p60: true, hd: false, cheats: false },
      nat: {}, gopt: {},
      opt: { start: 'lib', updates: true, res: '1.5x', filter: 'FSR', mode: 'eq', fps: '60', thermal: true, autoprof: true, layout: 'Xbox', rumble: true, touch: false, vol: 'Medio', out: 'Estéreo', showFps: true } };
  }
  renderVals() {
    const THEMES = @@THEMES@@;
    const RAW = @@GAMES@@;
    const st = this.state;
    const themeName = st.theme || this.props.tema || 'Aurora';
    const t = THEMES[themeName];
    const set = (patch) => this.setState(patch);
    const setOpt = (k, v) => this.setState({ opt: Object.assign({}, st.opt, { [k]: v }) });
    const segBtn = (on, label, pick) => ({ label: label, pressed: on ? 'true' : 'false', bg: on ? t.accent : 'transparent', fg: on ? t.accentInk : t.muted, pick: pick });
    const f = st.focus;
    const games = RAW.map((r, i) => {
      const on = i === f;
      const s = t.st[r[1]];
      const isNat = r[1] === 'Nativo' || !!st.nat[i];
      const s2 = isNat ? t.st['Nativo'] : s;
      return { title: r[0], status: isNat ? r[7] + ' FPS nativo' : r[2], hours: r[3], last: r[4], nativeOk: r[5], native: isNat, emu: r[6], natFps: r[7], ram: r[8], color: t.covers[i], sbg: s2[0], sfg: s2[1], on: on,
        scale: on ? 'translateY(-10px) scale(1.08)' : 'none', ring: on ? '0 0 0 3px ' + t.ring + ', 0 10px 24px rgba(0,0,0,0.28)' : 'none',
        dim: on ? '1' : '0.62', rowBg: on ? t.surface : 'transparent', rowRing: on ? 'inset 0 0 0 2px ' + t.ring : 'none',
        pick: () => set({ focus: i }), open: () => set({ focus: i, screen: 'game' }) };
    });
    const sel = games[f];
    const RAMDEV = 8;
    const fpsTxt = (v) => v ? v + ' FPS' : 'Sin datos';
    let rec;
    if (!sel.nativeOk) rec = { kind: 'emu', title: 'Mejor emulado.', why: 'Este juego todavía no tiene port nativo; Austral lo corre emulado con su perfil.', color: t.line };
    else if (sel.ram > RAMDEV) rec = { kind: 'emu', title: 'Mejor emulado.', why: 'El port de este juego necesita ' + sel.ram + ' GB de RAM y tu equipo tiene ' + RAMDEV + ' GB. Emulado va a ' + sel.emu + ' FPS estables.', color: '#E8A33D' };
    else if (sel.natFps > sel.emu) rec = { kind: 'nat', title: 'Mejor como port nativo.', why: 'Corre a ' + sel.natFps + ' FPS nativo contra ' + sel.emu + ' FPS emulado' + (sel.native ? '; ya lo tienes creado.' : '.'), color: t.accent };
    else rec = { kind: 'nat', title: 'Mejor como port nativo.', why: 'Mismos ' + sel.natFps + ' FPS que emulado, pero con menos calor y menos batería' + (sel.native ? '; ya lo tienes creado.' : '.'), color: t.accent };
    const g0 = { cfg: 'auto', run: sel.native ? 'nat' : 'emu', res: '1.5x', fps: '60', mode: 'eq', async: true, thermal: true, driver: 'Turnip', p60: true, hd: false, cheats: false };
    const go = Object.assign({}, g0, st.gopt[f] || {});
    if (!sel.native && go.run === 'nat') go.run = 'emu';
    const setG = (k, v) => this.setState({ gopt: Object.assign({}, st.gopt, { [f]: Object.assign({}, go, { [k]: v }) }) });
    const runOpts = [['emu', 'Emulado', true], ['nat', 'Port nativo', sel.native]].map((r) => Object.assign(segBtn(go.run === r[0], r[1], () => { if (r[2]) setG('run', r[0]); }), { op: r[2] ? '1' : '0.45' }));
    const n = games.length;
    const views = [['grid', 'Cuadrícula'], ['list', 'Lista'], ['shelf', 'Estante']].map((v) => {
      const on = v[0] === st.view;
      return Object.assign(segBtn(on, v[1], () => set({ view: v[0] })), { isGrid: v[0] === 'grid', isList: v[0] === 'list', isShelf: v[0] === 'shelf' });
    });
    const sources = ['Eden', 'Lemon'].map((nm) => segBtn(nm === st.src, nm, () => set({ src: nm })));
    const keysErr = st.keysError && !st.done.keys;
    const steps = [
      { k: 'keys', n: '1', title: 'Llaves (prod.keys)', idle: 'El archivo de llaves de tu propia consola.', ok: 'Llaves cargadas y verificadas.' },
      { k: 'fw', n: '2', title: 'Firmware', idle: 'El firmware de tu consola. Debe ser igual o más antiguo que tus llaves.', ok: 'Firmware 21.0.0 instalado.' },
      { k: 'games', n: '3', title: 'Carpeta de juegos', idle: 'Dónde guardas tus juegos (NSP, XCI, NSZ o XCZ).', ok: 'Encontramos tus juegos.' }
    ].map((d) => {
      const isDone = !!st.done[d.k];
      const err = d.k === 'keys' && keysErr;
      const markDone = () => set({ done: Object.assign({}, st.done, { [d.k]: true }) });
      return { title: d.title, mark: isDone ? '✓' : (err ? '!' : d.n),
        note: isDone ? d.ok : (err ? 'Estas llaves son más antiguas que tu firmware. Sácalas de nuevo desde tu consola actualizada.' : d.idle),
        noteColor: err ? '#E5484D' : t.muted, border: isDone ? t.accent : (err ? '#E5484D' : t.line),
        dotBg: isDone ? t.accent : (err ? '#E5484D' : t.surface2), dotFg: isDone ? t.accentInk : (err ? '#FFFFFF' : t.muted),
        button: isDone ? 'Cambiar' : (err ? 'Reintentar' : 'Elegir'),
        act: (d.k === 'keys' && !st.keysError && !isDone) ? () => set({ keysError: true }) : markDone };
    });
    const extras = [['p60', 'Parche 60 FPS'], ['hd', 'Texturas HD'], ['cheats', 'Trucos']].map((e) => {
      const on = !!st.extras[e[0]];
      return { label: e[1], pressed: on ? 'true' : 'false', track: on ? t.accent : t.line, side: on ? 'flex-end' : 'flex-start',
        flip: () => set({ extras: Object.assign({}, st.extras, { [e[0]]: !on }) }) };
    });
    const seg = (label, desc, opts, cur, onPick) => ({ label: label, desc: desc, isSeg: true, options: opts.map((o) => segBtn(o[0] === cur, o[1], () => onPick(o[0]))) });
    const tog = (label, desc, on, flip) => ({ label: label, desc: desc, isToggle: true, pressed: on ? 'true' : 'false', track: on ? t.accent : t.line, side: on ? 'flex-end' : 'flex-start', flip: flip });
    const info = (label, desc, value) => ({ label: label, desc: desc, isInfo: true, value: value });
    const btn = (label, desc, value, act) => ({ label: label, desc: desc, isButton: true, value: value, act: act });
    const o = st.opt;
    const optSeg = (k) => (v) => setOpt(k, v);
    const optTog = (k) => () => setOpt(k, !o[k]);
    const CATS = {
      general: ['General', [
        info('Idioma', 'El idioma de la app.', 'Español'),
        seg('Al abrir Austral', 'Qué pantalla aparece primero.', [['lib', 'Biblioteca'], ['last', 'Último juego']], o.start, optSeg('start')),
        tog('Buscar versiones nuevas', 'Avisa cuando hay una versión nueva de Austral.', o.updates, optTog('updates'))]],
      apariencia: ['Apariencia', [
        seg('Tema', 'La identidad visual de toda la app.', [['Glaciar', 'Glaciar'], ['Aurora', 'Aurora'], ['Cordillera', 'Cordillera']], themeName, (v) => set({ theme: v })),
        seg('Animaciones', 'Reducidas apaga el fondo en movimiento; Apagadas quita todo movimiento.', [['full', 'Completas'], ['reduced', 'Reducidas'], ['off', 'Apagadas']], st.anim, (v) => set({ anim: v })),
        seg('Vista de la biblioteca', 'También se cambia con L1 y R1.', [['grid', 'Cuadrícula'], ['list', 'Lista'], ['shelf', 'Estante']], st.view, (v) => set({ view: v })),
        tog('Mostrar FPS en partida', 'Un indicador pequeño en la esquina.', o.showFps, optTog('showFps'))]],
      graficos: ['Gráficos', [
        seg('Resolución', 'Auto la elige según el juego y tu equipo.', [['Auto', 'Auto'], ['1x', '1x'], ['1.5x', '1.5x'], ['2x', '2x']], o.res, optSeg('res')),
        seg('Escalado', 'Cómo se agranda la imagen.', [['Bilineal', 'Bilineal'], ['FSR', 'FSR'], ['Nítido', 'Nítido']], o.filter, optSeg('filter')),
        btn('Driver de la GPU', 'Turnip es el recomendado para tu Adreno 740.', 'Turnip, cambiar', () => {})]],
      rendimiento: ['Rendimiento', [
        seg('Modo', 'Equilibrado mantiene buena imagen sin calentar.', [['max', 'Máximo'], ['eq', 'Equilibrado'], ['bat', 'Batería']], o.mode, optSeg('mode')),
        seg('Límite de FPS', 'Sin límite puede gastar más batería.', [['30', '30'], ['60', '60'], ['none', 'Sin límite']], o.fps, optSeg('fps')),
        tog('Control térmico', 'Baja la resolución un paso antes de que el equipo se caliente.', o.thermal, optTog('thermal')),
        tog('Perfiles automáticos', 'Usa la mejor configuración probada para cada juego.', o.autoprof, optTog('autoprof'))]],
      mandos: ['Mandos', [
        seg('Distribución de botones', 'Intercambia A con B y X con Y.', [['Xbox', 'Xbox'], ['Nintendo', 'Nintendo']], o.layout, optSeg('layout')),
        tog('Vibración', 'Cuando el juego la usa.', o.rumble, optTog('rumble')),
        tog('Controles en pantalla', 'Para jugar con el táctil.', o.touch, optTog('touch'))]],
      audio: ['Audio', [
        seg('Volumen', 'Volumen del juego dentro de Austral.', [['Bajo', 'Bajo'], ['Medio', 'Medio'], ['Alto', 'Alto']], o.vol, optSeg('vol')),
        seg('Salida', 'Envolvente solo con audífonos compatibles.', [['Estéreo', 'Estéreo'], ['Envolvente', 'Envolvente']], o.out, optSeg('out'))]],
      datos: ['Datos', [
        btn('Traer datos desde Eden o Lemon', 'Llaves, firmware, partidas y ajustes desde su archivo .zip.', 'Importar', () => set({ screen: 'import' })),
        btn('Respaldar mis datos', 'Guarda todo en un .zip.', 'Exportar', () => {}),
        info('Llaves', 'prod.keys de tu consola.', 'Cargadas'),
        info('Firmware', 'Versión instalada.', '21.0.0')]],
      acerca: ['Acerca de', [
        info('Versión', 'Austral para Android.', 'Austral 0.1'),
        info('Basado en', 'Proyectos de código abierto.', 'Eden y Yuzu, con mejoras de Lemon'),
        info('Licencia', 'El código es público.', 'GPL-3.0'),
        btn('Intro', 'Vuelve a ver la animación de inicio.', 'Ver la intro', () => set({ screen: 'intro' }))]]
    };
    const catKeys = ['general', 'apariencia', 'graficos', 'rendimiento', 'mandos', 'audio', 'datos', 'acerca'];
    const cats = catKeys.map((k) => { const on = k === st.cat; return { label: CATS[k][0], current: on ? 'page' : 'false', bg: on ? t.surface : 'transparent', fg: on ? t.ink : t.muted, pick: () => set({ cat: k }) }; });
    const rowsSet = CATS[st.cat][1].map((r) => Object.assign({ isSeg: false, isToggle: false, isInfo: false, isButton: false, op: '1' }, r));
    const custom = go.cfg === 'custom';
    const lock = (r) => Object.assign(r, { op: custom ? '1' : '0.55' });
    const gSeg = (label, desc, opts, k) => lock(seg(label, desc, opts, go[k], (v) => { if (custom) setG(k, v); }));
    const gTog = (label, desc, k) => lock(tog(label, desc, !!go[k], () => { if (custom) setG(k, !go[k]); }));
    const xTog = (label, desc, k) => Object.assign(tog(label, desc, !!go[k], () => setG(k, !go[k])), { op: '1' });
    const rowsGame = [
      Object.assign(seg('Configuración', custom ? 'Tus cambios solo afectan a este juego.' : 'Usa la configuración probada para tu equipo.', [['auto', 'Perfil Austral'], ['custom', 'Personalizada']], go.cfg, (v) => setG('cfg', v)), { op: '1' }),
      gSeg('Resolución', 'Más alta se ve mejor y calienta más.', [['1x', '1x'], ['1.5x', '1.5x'], ['2x', '2x']], 'res'),
      gSeg('Límite de FPS', 'Para este juego.', [['30', '30'], ['60', '60']], 'fps'),
      gTog('Sombreadores asíncronos', 'Menos tirones; algún efecto puede aparecer un instante tarde.', 'async'),
      xTog('Parche 60 FPS', 'Parche de la comunidad para este juego.', 'p60'),
      xTog('Trucos', 'Editor de trucos traído de Lemon.', 'cheats')
    ].map((r) => Object.assign({ isSeg: false, isToggle: false, isInfo: false, isButton: false, op: '1' }, r));
    const lib = st.screen === 'library', sett = st.screen === 'settings';
    return {
      t: t, animClass: st.anim === 'off' ? 'lvl-off' : (st.anim === 'reduced' ? 'lvl-reduced' : 'lvl-full'),
      isAurora: themeName === 'Aurora', isGlaciar: themeName === 'Glaciar', isCord: themeName === 'Cordillera',
      isIntro: st.screen === 'intro', isWelcome: st.screen === 'welcome', isImport: st.screen === 'import', isImporting: st.screen === 'importing',
      isSteps: st.screen === 'steps', isLibrary: lib, isGame: st.screen === 'game', isPlay: st.screen === 'play', isSettings: sett,
      tabLibBg: lib ? t.accent : 'transparent', tabLibFg: lib ? t.accentInk : t.muted, tabSetBg: sett ? t.accent : 'transparent', tabSetFg: sett ? t.accentInk : t.muted,
      views: views, games: games, rows: games.slice(0, 6), sel: sel, sources: sources, src: st.src, steps: steps,
      allDone: st.done.keys && st.done.fw && st.done.games, extras: extras, canNative: sel.nativeOk && !sel.native,
      rec: rec, runOpts: runOpts, rowsGame: rowsGame, cmp: { emu: fpsTxt(sel.emu), nat: sel.nativeOk ? fpsTxt(sel.natFps) : 'No disponible' },
      runLabel: go.run === 'nat' ? 'nativo' : '', playFps: (go.run === 'nat' ? sel.natFps + ' FPS nativo' : (sel.emu || 30) + ' FPS, ' + go.res),
      isGameSettings: st.screen === 'gameSettings', showGame: st.screen === 'game' || st.screen === 'gameSettings',
      cfgNote: custom ? 'Configuración personalizada: los cambios solo afectan a este juego.' : 'Perfil Austral: la configuración probada para tu equipo. Elige Personalizada para cambiarla.', isConvert: st.screen === 'convert',
      goGameSettings: () => set({ screen: 'gameSettings', menu: false }), startConvert: () => set({ screen: 'convert' }),
      finishConvert: () => set({ screen: 'gameSettings', nat: Object.assign({}, st.nat, { [f]: true }), gopt: Object.assign({}, st.gopt, { [f]: Object.assign({}, go, { run: 'nat' }) }) }),
      isGrid: st.view === 'grid', isList: st.view === 'list', isShelf: st.view === 'shelf',
      shelfShift: 'translateX(' + (Math.max(0, f - 3) * -78) + 'px)', showFps: o.showFps, menuOpen: st.menu,
      cats: cats, catTitle: CATS[st.cat][0], rowsSet: rowsSet,
      introNext: () => set({ screen: 'welcome' }), goWelcome: () => set({ screen: 'welcome' }), goImport: () => set({ screen: 'import' }),
      startImport: () => set({ screen: 'importing' }), goSteps: () => set({ screen: 'steps' }), goLibrary: () => set({ screen: 'library', menu: false }),
      goSettings: () => set({ screen: 'settings' }), goGame: () => set({ screen: 'game', menu: false }), play: () => set({ screen: 'play', menu: false }),
      toggleMenu: () => set({ menu: !st.menu }), prev: () => set({ focus: (f - 1 + n) % n }), next: () => set({ focus: (f + 1) % n })
    };
  }
}
</script>
</body>
</html>
'''
themes = {k: {kk: vv for kk, vv in v.items()} for k, v in THEMES.items()}
hl = hint('L1','',True).replace('</span></span>','</span>') # unused
hints_lib = (f'<span style="display: flex; align-items: center; gap: 6px"><span style="padding: 1px 7px; border-radius: 6px; border: 1px solid {{{{t.line}}}}; font-weight: 700; color: {{{{t.ink}}}}">L1</span><span style="padding: 1px 7px; border-radius: 6px; border: 1px solid {{{{t.line}}}}; font-weight: 700; color: {{{{t.ink}}}}">R1</span>Cambiar vista</span>'
  + hint('A','Jugar') + hint('Y','Ordenar') + hint('X','Buscar') + hint('+','Ajustes'))
hints_set = hint('A','Cambiar') + hint('B','Volver') + (f'<span style="display: flex; align-items: center; gap: 6px"><span style="padding: 1px 7px; border-radius: 6px; border: 1px solid {{{{t.line}}}}; font-weight: 700; color: {{{{t.ink}}}}">L1</span><span style="padding: 1px 7px; border-radius: 6px; border: 1px solid {{{{t.line}}}}; font-weight: 700; color: {{{{t.ink}}}}">R1</span>Categoría</span>')
s = T
s = s.replace("@@HEADER_LIB@@", HEADER.replace("@@RIGHT@@", VIEWSW)).replace("@@HEADER_SET@@", HEADER.replace("@@RIGHT@@", ""))
s = s.replace("@@PLAYBTNS@@", PLAYBTNS).replace("@@HINTS_LIB@@", hints_lib).replace("@@HINTS_SET@@", hints_set)
s = s.replace("@@AURORA@@", AURORA).replace("@@GLACIAR@@", GLACIAR).replace("@@CORD@@", CORD)
s = s.replace("@@COVER@@", COVER).replace("@@SHEEN@@", SHEEN).replace("@@LOGO@@", LOGO)
s = s.replace("@@H@@", H).replace("@@BTN_A@@", BTN_A).replace("@@BTN_O@@", BTN_O)
s = s.replace("@@THEMES@@", json.dumps(themes, ensure_ascii=False)).replace("@@GAMES@@", json.dumps(GAMES, ensure_ascii=False).replace("false","false").replace("true","true"))
assert "@@" not in s
open(OUT, "w").write(s)
print(len(s))
