# export ZSH_DISABLE_COMPFIX=true
# Enable Powerlevel10k instant prompt. Should stay close to the top of ~/.zshrc.
# Initialization code that may require console input (password prompts, [y/n]
# confirmations, etc.) must go above this block; everything else may go below.
if [[ -r "${XDG_CACHE_HOME:-$HOME/.cache}/p10k-instant-prompt-${(%):-%n}.zsh" ]]; then
  source "${XDG_CACHE_HOME:-$HOME/.cache}/p10k-instant-prompt-${(%):-%n}.zsh"
fi

# Path to your Oh My Zsh installation.
export ZSH="$HOME/.oh-my-zsh"

ZSH_THEME="powerlevel10k/powerlevel10k"
ZSH_COLORIZE_TOOL=chroma
ZSH_COLORIZE_STYLE="colorful"
ZSH_COLORIZE_CHROMA_FORMATTER=terminal256
# Uncomment the following line to use hyphen-insensitive completion.
# Case-sensitive completion must be off. _ and - will be interchangeable.
HYPHEN_INSENSITIVE="true"


plugins=(git zsh-autosuggestions zsh-syntax-highlighting colorize eza extract colored-man-pages docker aliases)


export ZSH_COMPDUMP=$ZSH/cache/.zcompdump-$HOST
source $ZSH/oh-my-zsh.sh





export KNOWLEDGE_DB_PATH=/home/steve/.duckdb/db/knowledge.db



export QT_VERSION=6.10.1
export QT_ARCH=gcc_64
export QT_ROOT=/usr/lib/qt6
export QT_LIB=/usr/lib/x86_64-linux-gnu
export QT_LIB_PLUGINS=$QT_LIB/qt6/plugins
export PGMODELER_MAINDIR=~/code/pgmodeler
export PGMODELER_SOURCE=~/code/pgmodeler/pgmodeler
# export PGMODELER_VERSION=v1.2.2
export INSTALLATION_ROOT=~/code/pgmodeler/bin/$PGMODELER_VERSION
# export PGMODELER_DESKTOP_SHORTCUT=~/Desktop/pgModeler-$(echo $PGMODELER_VERSION).desktop
export PKG_CONFIG_PATH=/usr/lib/x86_64-linux-gnu/pkgconfig/



export PATH='/home/steve/.duckdb/cli/latest':$PATH

# export JAVA_8="/usr/lib/jvm/java-1.8.0-amazon-corretto"
# export JAVA_11="/usr/lib/jvm/java-11-amazon-corretto"
# export JAVA_17="/usr/lib/jvm/temurin-17-jdk-amd64"
# export JAVA_21="/usr/lib/jvm/java-1.21.0-openjdk-amd64"
# export JAVA_HOME="$JAVA_21"

# export JAVA_HOME="/usr/lib/jvm/msopenjdk-current"

export MVN_HOME="/usr/share/maven"
export PATH="$PATH:$JAVA_HOME/bin"
# export PKG_CONFIG_PATH=/usr/lib/x86_64-linux-gnu/pkgconfig:$PKG_CONFIG_PATH
# Created by `pipx` on 2025-07-04 07:13:57
export PATH="$PATH:/home/steve/.local/bin"

export PATH="$HOME/.local/bin:$PATH"

# For local LLM Inference setup:
eval "$(direnv hook bash)"



export HF_TOKEN=
export OPENAI_API_KEY=
export GITHUB_PERSONAL_ACCESS_TOKEN=
export GITHUB_PERSONAL_ACCESS_TOKEN2=
export DISCORD_BOT_TOKEN=
export QDRANT_API_KEY=

export PATH="$HOME/bin:$PATH"

# OLLAMA_CONTEXT_LENGTH=64000 ollama serve
# export OLLAMA_CONTEXT_LENGTH=8192
export OLLAMA_CONTEXT_LENGTH=64000
export OLLAMA_FLASH_ATTENTION=1
export OLLAMA_DEBUG=1
export OLLAMA_HOST=localhost:8888 # previous was 8888
export OLLAMA_API_BASE=http://localhost:8888
export OLLAMA_URL=http://localhost:8888
alias ollsrv='OLLAMA_CONTEXT_LENGTH=8192 ollama serve'

# opencode
export PATH=/home/steve/.opencode/bin:$PATH
export PATH="$HOME/.local/bin:$PATH"


export FPATH="/home/steve/.oh-my-zsh/custom/plugins/eza/completions/zsh:$FPATH"

export LS_COLORS='rs=0:di=01;34:ln=01;36:mh=00:pi=40;33:so=01;35:do=01;35:bd=40;33;01:cd=40;33;01:or=40;31;01:mi=00:su=37;41:sg=30;43:ca=00:tw=30;42:ow=34;42:st=37;44:ex=01;32:*.tar=01;31:*.tgz=01;31:*.arc=01;31:*.arj=01;31:*.taz=01;31:*.lha=01;31:*.lz4=01;31:*.lzh=01;31:*.lzma=01;31:*.tlz=01;31:*.txz=01;31:*.tzo=01;31:*.t7z=01;31:*.zip=01;31:*.z=01;31:*.dz=01;31:*.gz=01;31:*.lrz=01;31:*.lz=01;31:*.lzo=01;31:*.xz=01;31:*.zst=01;31:*.tzst=01;31:*.bz2=01;31:*.bz=01;31:*.tbz=01;31:*.tbz2=01;31:*.tz=01;31:*.deb=01;31:*.rpm=01;31:*.jar=01;31:*.war=01;31:*.ear=01;31:*.sar=01;31:*.rar=01;31:*.alz=01;31:*.ace=01;31:*.zoo=01;31:*.cpio=01;31:*.7z=01;31:*.rz=01;31:*.cab=01;31:*.wim=01;31:*.swm=01;31:*.dwm=01;31:*.esd=01;31:*.avif=01;35:*.jpg=01;35:*.jpeg=01;35:*.mjpg=01;35:*.mjpeg=01;35:*.gif=01;35:*.bmp=01;35:*.pbm=01;35:*.pgm=01;35:*.ppm=01;35:*.tga=01;35:*.xbm=01;35:*.xpm=01;35:*.tif=01;35:*.tiff=01;35:*.png=01;35:*.svg=01;35:*.svgz=01;35:*.mng=01;35:*.pcx=01;35:*.mov=01;35:*.mpg=01;35:*.mpeg=01;35:*.m2v=01;35:*.mkv=01;35:*.webm=01;35:*.webp=01;35:*.ogm=01;35:*.mp4=01;35:*.m4v=01;35:*.mp4v=01;35:*.vob=01;35:*.qt=01;35:*.nuv=01;35:*.wmv=01;35:*.asf=01;35:*.rm=01;35:*.rmvb=01;35:*.flc=01;35:*.avi=01;35:*.fli=01;35:*.flv=01;35:*.gl=01;35:*.dl=01;35:*.xcf=01;35:*.xwd=01;35:*.yuv=01;35:*.cgm=01;35:*.emf=01;35:*.ogv=01;35:*.ogx=01;35:*.aac=00;36:*.au=00;36:*.flac=00;36:*.m4a=00;36:*.mid=00;36:*.midi=00;36:*.mka=00;36:*.mp3=00;36:*.mpc=00;36:*.ogg=00;36:*.ra=00;36:*.wav=00;36:*.oga=00;36:*.opus=00;36:*.spx=00;36:*.xspf=00;36:*~=00;90:*#=00;90:*.bak=00;90:*.crdownload=00;90:*.dpkg-dist=00;90:*.dpkg-new=00;90:*.dpkg-old=00;90:*.dpkg-tmp=00;90:*.old=00;90:*.orig=00;90:*.part=00;90:*.rej=00;90:*.rpmnew=00;90:*.rpmorig=00;90:*.rpmsave=00;90:*.swp=00;90:*.tmp=00;90:*.ucf-dist=00;90:*.ucf-new=00;90:*.ucf-old=00;90:';


eval "$(/home/steve/.local/bin/mise activate zsh)"





# cds completion start

# compinit can be removed here if loaded elsewhere in the script
autoload -Uz compinit && compinit

CDS_PROFILE=$(cds completion --shell zsh --profile 2> /dev/null) || CDS_PROFILE=""
if [ -r "$CDS_PROFILE" ]; then
    . "$CDS_PROFILE"
fi

# cds completion end


## FZF fuzzy completions
# Set up fzf key bindings and fuzzy completion
# source <(fzf --zsh)
# eval "$(fzf --bash)"
## End FZF completions
# Upgrading FZF:
# cd ~/.fzf && git pull && ./install
##



alias nvitop="uvx nvitop"

alias gpu='gpustat --show-cmd --show-pid'

alias gride='/home/steve/groovy_ide/groovy_ide_launch_linux.sh'
alias groovy_ide='gride'

alias condainit='source ~/anaconda3/bin/activate && conda init --all'


alias ca='cursor-agent'
alias ch='code_helper'
alias codeh='code_helper'
alias pbpaste='xclip -selection clipboard -o'
# Batcat + FZF search preview
# alias fzbat='fzf --preview "bat --color=always --style=numbers --line-range=:500 {}"fzf --preview "bat --color=always --style=numbers --line-range=:500 {}"'



# ${ZSH_CUSTOM:-~/.oh-my-zsh/custom}
alias ogls='ls' # creates backup refs to og cmds
alias code='"/mnt/c/Users/steve/AppData/Local/Programs/Microsoft VS Code/bin/code"'

#alias reload="source ~/.zshrc"
alias reload="omz reload && p10k reload"
alias rl="reload"
alias np="notepad"
alias zrc="code ~/.zshrc"
# alias ll="ls -lah"
# alias ls="ls -lah"
# alias la="ls -lah"
alias cdh="cd ~"


# eza alternatives to ls
# alias lz='eza --long --header --git'


alias rm='rm -i'
alias cp='cp -i'
alias mv='mv -i'

# colorize versions
alias cat='ccat'
alias less='cless'


## Default to human readable figures
# alias df='df -h'
# alias du='du -h'
alias du='ncdu'
alias df='ncdu'


## Misc :)
alias less='less -r'                          # raw control characters
alias whence='type -a'                        # where, of a sort
alias grep='grep --color'                     # show differences in colour
alias egrep='egrep --color=auto'              # show differences in colour
alias fgrep='fgrep --color=auto'              # show differences in colour


# Java
alias java8="$JAVA_8/bin/java"
alias java11="$JAVA_11/bin/java"
alias java17="$JAVA_17/bin/java"


# NPM Aliases
alias cds='npx cds'
alias ui5='npx ui5'

# NPX Specific Aliases
alias pn=pnpm
alias prettier='npx prettier'
alias tsx='npx tsx'


# eza aliases
alias lz='eza --long --header'
alias lext='lz -sext'
alias lzc='lz --color-scale-mode=gradient'
alias ezaRR='lzc --recurse'
alias ezaR='ezaRR --level 3'
alias lsRR='ezaRR'
alias lsR='ezaR'
alias ll='lext --group-directories-last --size --color=auto -s name'
alias ls='lext --group-directories-last'
alias la='lext --group-directories-last -aZ '
alias lA='lext --group-directories-last -a --total-size'





# function diff_ab() {
#   diff  <(cd folder1; find . -type f -print0 | xargs -0 md5sum | sort) \
#         <(cd folder2; find . -type f -print0 | xargs -0 md5sum | sort)
#   # diff -r folder1 folder2
# }

function powerline_precmd() {
    PS1="$(powerline-shell --shell zsh $?)"
}

function install_powerline_precmd() {
  for s in "${precmd_functions[@]}"; do
    if [ "$s" = "powerline_precmd" ]; then
      return
    fi
  done
  precmd_functions+=(powerline_precmd)
}

if [ "$TERM" != "linux" -a -x "$(command -v powerline-shell)" ]; then
    # install_powerline_precmd
fi





source ~/powerlevel10k/powerlevel10k.zsh-theme

# To customize prompt, run `p10k configure` or edit ~/.p10k.zsh.
[[ ! -f ~/.p10k.zsh ]] || source ~/.p10k.zsh


# PulseAudio/ASLA (Audio microphone input in WSL)
export PULSE_SERVER=/mnt/wslg/PulseServer
export HOST_IP="$(ip route |awk '/^default/{print $3}')"
export PULSE_SERVER="tcp:$HOST_IP"






export NVM_DIR="$HOME/.nvm"
[ -s "$NVM_DIR/nvm.sh" ] && \. "$NVM_DIR/nvm.sh"  # This loads nvm
[ -s "$NVM_DIR/bash_completion" ] && \. "$NVM_DIR/bash_completion"  # This loads nvm bash_completion

# pnpm
export PNPM_HOME="/home/steve/.local/share/pnpm"
case ":$PATH:" in
  *":$PNPM_HOME:"*) ;;
  *) export PATH="$PNPM_HOME:$PATH" ;;
esac
# pnpm end




# bun completions
[ -s "/home/steve/.bun/_bun" ] && source "/home/steve/.bun/_bun"

# bun
export BUN_INSTALL="$HOME/.bun"
export PATH="$BUN_INSTALL/bin:$PATH"





yt() {
    if [ "$#" -eq 0 ] || [ "$#" -gt 2 ]; then
        echo "Usage: yt [-t | --timestamps] youtube-link"
        echo "Use the '-t' flag to get the transcript with timestamps."
        return 1
    fi

    transcript_flag="--transcript"
    if [ "$1" = "-t" ] || [ "$1" = "--timestamps" ]; then
        transcript_flag="--transcript-with-timestamps"
        shift
    fi
    local video_link="$1"
    fabric -y "$video_link" $transcript_flag
}


export PATH="$HOME/.npm-global/bin:$PATH"

eval "$(/home/linuxbrew/.linuxbrew/bin/brew shellenv zsh)"


#THIS MUST BE AT THE END OF THE FILE FOR SDKMAN TO WORK!!!
export SDKMAN_DIR="$HOME/.sdkman"
[[ -s "$HOME/.sdkman/bin/sdkman-init.sh" ]] && source "$HOME/.sdkman/bin/sdkman-init.sh"